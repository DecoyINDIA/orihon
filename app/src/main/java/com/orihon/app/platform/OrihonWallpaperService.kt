package com.orihon.app.platform

import android.app.KeyguardManager
import android.app.WallpaperManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.service.wallpaper.WallpaperService
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.SurfaceHolder
import androidx.core.content.ContextCompat
import com.orihon.app.BuildConfig
import com.orihon.core.CoreSchedule
import java.time.Duration
import java.time.ZonedDateTime

internal fun wallpaperSurfaceFor(preview: Boolean, flags: Int, keyguardShowing: () -> Boolean): WallpaperSurface = when {
    preview -> WallpaperSurface.PREVIEW
    flags == WallpaperManager.FLAG_SYSTEM -> WallpaperSurface.HOME
    flags == WallpaperManager.FLAG_LOCK -> WallpaperSurface.LOCK_PAPER
    keyguardShowing() -> WallpaperSurface.LOCK_PAPER
    else -> WallpaperSurface.HOME
}

/** No frame loop, wake lock, sensor, network call, or drawing while hidden. */
class OrihonWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine = PaperEngine()

    inner class PaperEngine : Engine() {
        private val renderThread = HandlerThread("Orihon wallpaper").apply { start() }
        private val handler = Handler(renderThread.looper)
        private var renderer: WallpaperRenderer? = null
        @Volatile private var surfaceReady = false
        @Volatile private var visible = false
        @Volatile private var destroyed = false
        @Volatile private var destinationFlags = 0
        private var receiverRegistered = false
        private val redraw = Runnable { renderFrame() }
        private val tick = Runnable { renderFrame() }
        private val retry = Runnable { renderFrame(allowRetry = false) }
        private val keyguard by lazy { getSystemService(KeyguardManager::class.java) }
        private val artworkGesture by lazy {
            GestureDetector(this@OrihonWallpaperService, object : GestureDetector.SimpleOnGestureListener() {
                override fun onDown(event: MotionEvent) = true

                override fun onDoubleTap(event: MotionEvent): Boolean {
                    handler.post {
                        if (visible && !destroyed) (application as? WallpaperSceneSource)?.nextArtwork()
                    }
                    return true
                }
            }).apply { setIsLongpressEnabled(false) }
        }
        private val appChanges = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) { requestFrame() }
        }
        private val systemChanges = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) { requestFrame() }
        }

        override fun onCreate(holder: SurfaceHolder) {
            super.onCreate(holder)
            setOffsetNotificationsEnabled(false)
            setTouchEventsEnabled(BuildConfig.ARTWORK_REVIEW && !isPreview)
            if (Build.VERSION.SDK_INT >= 34) destinationFlags = wallpaperFlags
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_TIME_CHANGED)
                addAction(Intent.ACTION_TIMEZONE_CHANGED)
                addAction(Intent.ACTION_DATE_CHANGED)
                addAction(Intent.ACTION_USER_PRESENT)
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_SCREEN_OFF)
                addAction(Intent.ACTION_CONFIGURATION_CHANGED)
            }
            // These intents are protected broadcasts. SystemUI can run with a different UID.
            ContextCompat.registerReceiver(this@OrihonWallpaperService, systemChanges, filter, ContextCompat.RECEIVER_EXPORTED)
            ContextCompat.registerReceiver(this@OrihonWallpaperService, appChanges, IntentFilter(ACTION_REFRESH),
                ContextCompat.RECEIVER_NOT_EXPORTED)
            receiverRegistered = true
        }

        override fun onTouchEvent(event: MotionEvent) {
            if (BuildConfig.ARTWORK_REVIEW && !isPreview && visible &&
                destinationFlags != WallpaperManager.FLAG_LOCK && keyguard?.isKeyguardLocked != true) {
                artworkGesture.onTouchEvent(event)
            }
        }

        override fun onVisibilityChanged(isVisible: Boolean) {
            visible = isVisible
            if (isVisible) requestFrame()
            else cancelFrames()
        }

        override fun onSurfaceCreated(holder: SurfaceHolder) {
            super.onSurfaceCreated(holder)
            surfaceReady = true
            requestFrame()
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            surfaceReady = true
            requestFrame()
        }

        override fun onSurfaceRedrawNeeded(holder: SurfaceHolder) { requestFrame() }

        override fun onWallpaperFlagsChanged(which: Int) {
            destinationFlags = which
            requestFrame()
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            surfaceReady = false
            cancelFrames()
            super.onSurfaceDestroyed(holder)
        }

        private fun requestFrame() {
            handler.removeCallbacks(redraw)
            if (!destroyed && visible && surfaceReady) handler.post(redraw)
        }

        private fun cancelFrames() {
            handler.removeCallbacks(redraw)
            handler.removeCallbacks(tick)
            handler.removeCallbacks(retry)
        }

        private fun renderFrame(allowRetry: Boolean = true) {
            handler.removeCallbacks(tick)
            handler.removeCallbacks(retry)
            if (destroyed || !visible || !surfaceReady) return
            val now = ZonedDateTime.now()
            // Keyguard describes the whole display, which can cover a separate Home engine during unlock.
            val role = wallpaperSurfaceFor(isPreview, destinationFlags) {
                keyguard?.isKeyguardLocked == true
            }
            val source = application as? WallpaperSceneSource ?: return
            val scene = source.sceneForWallpaper(now, role)
            if (renderer == null) {
                val renderingContext = if (Build.VERSION.SDK_INT >= 29) displayContext ?: this@OrihonWallpaperService else this@OrihonWallpaperService
                renderer = WallpaperRenderer(renderingContext)
            }
            var canvas: android.graphics.Canvas? = null
            var drawn = false
            var posted = false
            try {
                if (surfaceHolder.surface.isValid) {
                    canvas = surfaceHolder.lockCanvas()
                    if (canvas != null) {
                        renderer?.draw(canvas, scene, now, role)
                        drawn = true
                    }
                }
            } catch (_: IllegalArgumentException) {
                // The system may destroy a surface between isValid and lockCanvas.
            } catch (_: IllegalStateException) {
                // A concurrent launcher transition will request a fresh surface.
            } finally {
                canvas?.let {
                    posted = runCatching { surfaceHolder.unlockCanvasAndPost(it) }.isSuccess
                    // Wallpaper-picker previews never consume a Shuffle page or mark a lived day.
                    if (posted && drawn && !isPreview) source.onWallpaperScenePresented(scene)
                }
            }
            if (!destroyed && visible && surfaceReady) {
                if (allowRetry && !(drawn && posted)) {
                    // Surface replacement may race the first visible frame. Retry once before the minute tick.
                    handler.postDelayed(retry, 250)
                } else {
                    val instant = java.time.Instant.now()
                    val delay = Duration.between(instant, CoreSchedule.nextMinute(instant)).toMillis().coerceAtLeast(1)
                    handler.postDelayed(tick, delay)
                }
            }
        }

        override fun onDestroy() {
            destroyed = true
            visible = false
            handler.removeCallbacksAndMessages(null)
            if (receiverRegistered) {
                unregisterReceiver(systemChanges)
                unregisterReceiver(appChanges)
                receiverRegistered = false
            }
            handler.post { renderer?.close(); renderer = null; renderThread.quitSafely() }
            super.onDestroy()
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.orihon.app.WALLPAPER_CHANGED"
        fun refresh(context: Context) {
            context.sendBroadcast(Intent(ACTION_REFRESH).setPackage(context.packageName))
        }
    }
}
