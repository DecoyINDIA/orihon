package com.orihon.app.platform

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import com.orihon.core.ClockDepth
import com.orihon.core.ClockLayout
import com.orihon.core.ClockSettings
import org.json.JSONObject
import org.json.JSONArray
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate
import java.time.ZoneOffset
import java.io.File
import java.security.MessageDigest
import java.util.Properties
import java.util.zip.ZipFile

/** Native Android/Skia font raster checks. These are host tests, not OEM/device results. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "en-rUS-w360dp-h800dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WallpaperRendererTest {
    private val context get() = RuntimeEnvironment.getApplication()
    private val midnight = LocalDate.of(2028, 1, 1).atStartOfDay(ZoneOffset.UTC)

    @Test fun everyMinuteAcrossAllPackagedFoldsAndBothThemesPreservesDigitBudget() {
        val production = System.getProperty("orihon.validateProductionArt", "false").toBoolean()
        val folders = packagedFoldFolders()
        assertTrue("Clock validation requires actual packaged artwork", folders.isNotEmpty())
        if (!production) assertTrue("Reference coverage must be exactly the three supplied folds",
            folders == listOf("folds/2028/001", "folds/2028/035", "folds/2028/189"))
        android.provider.Settings.System.putString(context.contentResolver, android.provider.Settings.System.TIME_12_24, "24")
        val frame = Bitmap.createBitmap(1080, 2400, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(frame)
        var frames = 0
        val missingDepth = mutableListOf<String>()
        try {
            WallpaperRenderer(context).use { renderer ->
                for (folder in folders) for (dark in listOf(false, true)) {
                    val scene = scene(folder, dark)
                    var overlappingFrames = 0
                    for (minute in 0 until 1440) {
                        renderer.draw(canvas, scene, midnight.plusMinutes(minute.toLong()), WallpaperSurface.HOME)
                        val solution = renderer.lastDepthSolution
                        assertNotNull(solution)
                        assertTrue("Fold $folder dark=$dark minute=$minute clipped", solution!!.fitsViewport)
                        assertTrue("Fold $folder dark=$dark minute=$minute hides ${solution.maxOcclusion}",
                            solution.maxOcclusion <= scene.clock.occlusionBudget + .000001)
                        if (solution.maxOcclusion > .0001) overlappingFrames++
                        if (minute == 9 * 60 + 41) {
                            val sample = File(System.getProperty("orihon.projectRoot"),
                                "build/reports/clock/previews/${folder.replace('/', '-')}-${if (dark) "dark" else "light"}.png")
                            requireNotNull(sample.parentFile).mkdirs()
                            sample.outputStream().use { frame.compress(Bitmap.CompressFormat.PNG, 100, it) }
                        }
                        frames++
                    }
                    if (overlappingFrames == 0) {
                        missingDepth += "$folder dark=$dark"
                        val diagnostic = File(System.getProperty("orihon.projectRoot"),
                            "build/reports/clock/${folder.replace('/', '-')}-${if (dark) "dark" else "light"}.png")
                        requireNotNull(diagnostic.parentFile).mkdirs()
                        diagnostic.outputStream().use { frame.compress(Bitmap.CompressFormat.PNG, 100, it) }
                    }
                }
            }
        } finally { frame.recycle() }
        assertTrue("Every packaged fold needs both variants and all minute values", frames == folders.size * 2880)
        assertTrue("These compositions never create the depth signature: $missingDepth", missingDepth.isEmpty())
        val root = File(requireNotNull(System.getProperty("orihon.projectRoot")))
        val sources = listOf(
            "app/src/main/java/com/orihon/app/platform/WallpaperRenderer.kt",
            "app/src/main/java/com/orihon/app/platform/SubjectArt.kt",
            "app/src/main/java/com/orihon/app/platform/WallpaperScene.kt",
            "core/src/main/kotlin/com/orihon/core/Clock.kt",
            "app/src/test/java/com/orihon/app/platform/WallpaperRendererTest.kt",
        ) + File(root, "app/src/main/res/font").listFiles().orEmpty().map { it.relativeTo(root).invariantSeparatorsPath }
        val sourceHashes = JSONObject().apply { sources.sorted().forEach { put(it, sha256(File(root, it).readBytes())) } }
        val assetHashes = JSONObject().apply {
            folders.forEach { dir ->
                listOf("meta.json", "subject_light.webp", "subject_dark.webp").forEach { name ->
                    put("$dir/$name", context.assets.open("$dir/$name").use { sha256(it.readBytes()) })
                }
            }
        }
        val scope = if (production) "production" else "reference"
        val report = JSONObject().put("scope", scope).put("passed", true)
            .put("fold_paths", JSONArray(folders)).put("frames", frames).put("minutes_per_fold", 1440)
            .put("variants", JSONArray(listOf("light", "dark"))).put("width", 1080).put("height", 2400)
            .put("sdk", 35).put("hour_format", "24").put("graphics", "Robolectric native Android/Skia")
            .put("asset_sha256", assetHashes).put("source_sha256", sourceHashes)
        File(root, "build/reports/clock/$scope-clock.json").apply { requireNotNull(parentFile).mkdirs(); writeText(report.toString(2)) }
    }

    private fun sha256(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256").digest(bytes)
        .joinToString("") { "%02x".format(it) }

    @Test fun landscapeWithLargeLowForegroundClockFitsTheViewport() {
        WallpaperRenderer(context).use { renderer ->
            val frame = renderer.renderBitmap(1600, 720, scene(35, true).copy(clock = ClockSettings(
                layout = ClockLayout.STACKED, depth = ClockDepth.IN_FRONT, sizeScale = 1.4f, verticalFraction = .45f)),
                midnight.plusHours(23).plusMinutes(59), WallpaperSurface.HOME)
            frame.recycle()
            assertTrue(requireNotNull(renderer.lastDepthSolution).fitsViewport)
        }
    }

    @Test fun lockPaperHasNoClockLayer() {
        WallpaperRenderer(context).use { renderer ->
            val frame = renderer.renderBitmap(360, 800, scene(1, false), midnight, WallpaperSurface.LOCK_PAPER)
            frame.recycle()
            assertTrue(renderer.lastDepthSolution == null)
        }
    }

    private fun scene(id: Int, dark: Boolean): WallpaperScene {
        return scene("folds/2028/${id.toString().padStart(3, '0')}", dark)
    }

    private fun packagedFoldFolders(): List<String> {
        // Robolectric 4.18's native AssetManager can open these assets but omits directory
        // entries when listing an APK that contains only file entries. Enumerate the actual
        // AGP test APK instead; every discovered image is still opened/decoded by Android.
        val properties = Properties()
        requireNotNull(javaClass.classLoader?.getResourceAsStream("com/android/tools/test_config.properties"))
            .use { properties.load(it) }
        val path = requireNotNull(properties.getProperty("android_resource_apk"))
        val apk = File(path).let { if (it.isAbsolute) it else File(System.getProperty("orihon.projectRoot"), "app/$path") }
        return ZipFile(apk).use { zip -> zip.entries().asSequence()
            .map { it.name }.filter { it.startsWith("assets/") && it.endsWith("/subject_light.webp") }
            .map { it.removePrefix("assets/").removeSuffix("/subject_light.webp") }.sorted().toList() }
    }

    private fun scene(folder: String, dark: Boolean): WallpaperScene {
        val id = folder.substringAfterLast('/').toInt()
        val meta = context.assets.open("$folder/meta.json").bufferedReader().use { JSONObject(it.readText()) }
        val path = "$folder/subject_${if (dark) "dark" else "light"}.webp"
        val sample = context.assets.open(path).use { BitmapFactory.decodeStream(it, null,
            BitmapFactory.Options().apply { inSampleSize = 8 }) }
        assertNotNull("Asset must decode in Android before an occlusion result counts", sample)
        val pixels = IntArray(sample!!.width * sample.height)
        sample.getPixels(pixels, 0, sample.width, 0, 0, sample.width, sample.height)
        assertTrue("Subject must contain visible alpha", pixels.any { it ushr 24 > 0 })
        sample.recycle()
        fun anchor(name: String): SubjectAnchor {
            val data = meta.getJSONObject("anchor").getJSONObject(name)
            return SubjectAnchor(data.getDouble("x").toFloat(), data.getDouble("y").toFloat(), data.getDouble("scale").toFloat())
        }
        return WallpaperScene(path, id,
            meta.getString("name"), meta.optString("field_note"), dark,
            clockAnchor = anchor("clock"), quietAnchor = anchor("quiet"))
    }
}
