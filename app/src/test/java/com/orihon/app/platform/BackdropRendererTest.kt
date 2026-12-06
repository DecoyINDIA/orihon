package com.orihon.app.platform

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import com.orihon.app.R
import com.orihon.core.ClockLayout
import com.orihon.core.ClockSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.FileNotFoundException
import java.time.ZonedDateTime
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BackdropRendererTest {
    @Test fun backdropIsCoverFittedCachedAndUsesInkOnPaper() {
        val pale = Color.rgb(210, 194, 170)
        val deep = Color.rgb(55, 45, 70)
        val context = RuntimeEnvironment.getApplication()
        val grain = BitmapFactory.decodeResource(context.resources, R.drawable.paper_grain)
        val plates = mapOf("primary" to plate(deep), "alternate" to plate(pale))
        val opened = mutableListOf<String>()
        val scene = WallpaperScene(null, 1, "", "", false, ClockSettings(layout = ClockLayout.NONE),
            backdropAssetPath = "primary")
        val minute = ZonedDateTime.parse("2028-01-01T09:11:00Z")
        WallpaperRenderer(context) { path ->
            opened += path
            ByteArrayInputStream(plates[path] ?: throw FileNotFoundException(path))
        }.use { renderer ->
            fun assertPlate(frameScene: WallpaperScene, time: ZonedDateTime, colour: Int) {
                val frame = renderer.renderBitmap(160, 480, frameScene, time)
                try {
                    for (x in 0 until frame.width) {
                        val pixel = frame.getPixel(x, 8)
                        val transmission = 1f - Color.alpha(grain.getPixel(x % grain.width, 8)) / 255f
                        assertEquals(255, Color.alpha(pixel))
                        // The saturated strips at the source edges are outside the centered cover crop.
                        assertTrue(abs(Color.red(pixel) - Color.red(colour) * transmission) <= 2)
                        assertTrue(abs(Color.green(pixel) - Color.green(colour) * transmission) <= 2)
                        assertTrue(abs(Color.blue(pixel) - Color.blue(colour) * transmission) <= 2)
                    }
                    assertTrue((0 until frame.width).map { frame.getPixel(it, 8) }.distinct().size > 1)
                } finally { frame.recycle() }
            }
            assertPlate(scene, minute, deep)
            assertEquals(WallpaperRenderer.INK, renderer.autoClockColour)
            assertPlate(scene, minute.plusMinutes(1), deep)
            assertEquals(listOf("primary"), opened)
            assertPlate(scene.copy(backdropAssetPath = "alternate"), minute, pale)
            assertPlate(scene.copy(backdropAssetPath = "missing"), minute, WallpaperRenderer.KOZO)
            assertPlate(scene.copy(backdropAssetPath = null), minute, WallpaperRenderer.KOZO)
            assertEquals(listOf("primary", "alternate", "missing"), opened)
        }
        grain.recycle()
    }

    private fun plate(base: Int): ByteArray {
        val bitmap = Bitmap.createBitmap(12, 24, Bitmap.Config.ARGB_8888)
        try {
            bitmap.eraseColor(base)
            for (y in 0 until bitmap.height) {
                bitmap.setPixel(0, y, Color.RED)
                bitmap.setPixel(bitmap.width - 1, y, Color.BLUE)
            }
            return ByteArrayOutputStream().also { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
        } finally { bitmap.recycle() }
    }
}
