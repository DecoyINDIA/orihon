package com.orihon.app.platform

import com.orihon.core.ClockSettings
import java.time.ZonedDateTime

/** x is the canvas centre, y the canvas top; scale is canvas width / viewport width. */
data class SubjectAnchor(val x: Float = .5f, val y: Float = .36f, val scale: Float = .88f)

data class SubjectFraming(val verticalOffset: Float = 0f, val zoom: Float = 1f) {
    fun normalized() = SubjectFraming(
        if (verticalOffset.isFinite()) verticalOffset.coerceIn(-.20f, .20f) else 0f,
        if (zoom.isFinite()) zoom.coerceIn(.65f, 1.35f) else 1f,
    )
}

/** Normalized visible bounds on an independently composited subject canvas. */
data class SubjectBounds(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    fun place(legacy: SubjectAnchor, aspect: Float, quiet: Boolean, framing: SubjectFraming): SubjectAnchor {
        val width = right - left
        val height = (bottom - top) * aspect
        val desiredWidth = (legacy.scale * width + .12f).coerceIn(.72f, .92f)
        val defaultScale = minOf(desiredWidth / width, (if (quiet) .48f else .53f) / height)
        val centerY = if (quiet) maxOf(.575f, .30f + height * defaultScale / 2f) else .575f
        val scale = (defaultScale * framing.zoom).coerceIn(.1f, 1.65f)
        return SubjectAnchor(
            x = .5f + (.5f - (left + right) / 2f) * scale,
            y = centerY + framing.verticalOffset - (top + bottom) / 2f * aspect * scale,
            scale = scale,
        )
    }
}

enum class WallpaperSurface { HOME, LOCK_PAPER, PREVIEW }

data class WallpaperScene(
    val subjectAssetPath: String?,
    val foldNo: Int,
    val name: String,
    val fieldNote: String,
    val dark: Boolean,
    val clock: ClockSettings = ClockSettings(),
    val clockAnchor: SubjectAnchor = SubjectAnchor(),
    val quietAnchor: SubjectAnchor = SubjectAnchor(y = .42f),
    val contentMissing: Boolean = false,
    val presentationToken: String? = null,
    val backdropAssetPath: String? = null,
    val subjectBounds: SubjectBounds? = null,
    val framing: SubjectFraming = SubjectFraming(),
)

/** Application implements this durable bridge. A service can start before any Activity exists. */
interface WallpaperSceneSource {
    fun sceneForWallpaper(now: ZonedDateTime, surface: WallpaperSurface): WallpaperScene
    fun onWallpaperScenePresented(scene: WallpaperScene) {}
    fun nextArtwork()
}
