package com.orihon.app.platform

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import com.orihon.app.R

data class WallpaperCapabilities(
    val supportsWallpaper: Boolean,
    val canSetWallpaper: Boolean,
    val lockDepthVerified: Boolean = false,
    val explanation: String,
)

enum class StaticTarget { HOME, LOCK, BOTH }

object WallpaperActions {
    fun isOrihonLive(context: Context, destination: Int = WallpaperManager.FLAG_SYSTEM): Boolean = runCatching {
        val manager = WallpaperManager.getInstance(context)
        val info = if (Build.VERSION.SDK_INT >= 34) manager.getWallpaperInfo(destination)
        else if (destination == WallpaperManager.FLAG_SYSTEM) manager.wallpaperInfo else null
        info?.component == ComponentName(context, OrihonWallpaperService::class.java)
    }.getOrDefault(false)

    fun capabilities(context: Context): WallpaperCapabilities {
        val manager = WallpaperManager.getInstance(context)
        val supported = manager.isWallpaperSupported
        val allowed = manager.isSetWallpaperAllowed
        return WallpaperCapabilities(
            supported, allowed, false,
            when {
                !supported -> context.getString(R.string.wallpaper_unsupported)
                !allowed -> context.getString(R.string.wallpaper_restricted)
                else -> context.getString(R.string.wallpaper_capability_home_depth)
            },
        )
    }

    fun livePickerIntent(context: Context): Intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER)
        .putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
            ComponentName(context, OrihonWallpaperService::class.java))

    /** Run on Dispatchers.IO. Static exports intentionally have no clock, which would freeze. */
    fun setStatic(context: Context, bitmap: Bitmap, target: StaticTarget): Result<Unit> = runCatching {
        val manager = WallpaperManager.getInstance(context)
        check(manager.isWallpaperSupported && manager.isSetWallpaperAllowed) {
            "Wallpaper changes are unavailable on this phone."
        }
        val flags = when (target) {
            StaticTarget.HOME -> WallpaperManager.FLAG_SYSTEM
            StaticTarget.LOCK -> WallpaperManager.FLAG_LOCK
            StaticTarget.BOTH -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
        }
        check(manager.setBitmap(bitmap, null, true, flags) > 0) { "Android did not set the wallpaper." }
    }
}
