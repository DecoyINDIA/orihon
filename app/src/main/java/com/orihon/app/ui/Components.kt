package com.orihon.app.ui

import com.orihon.app.BuildConfig

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import android.animation.ValueAnimator
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.orihon.app.data.FoldContent
import com.orihon.app.data.OrihonRepository
import com.orihon.app.platform.openSubject
import com.orihon.app.platform.WallpaperRenderer
import com.orihon.app.platform.WallpaperScene
import com.orihon.app.platform.WallpaperSurface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.ZonedDateTime

@Composable
fun Eyebrow(text: String, modifier: Modifier = Modifier) {
    Text(text.uppercase(), modifier, style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .72f))
}

@Composable
fun PageHeader(title: String, subtitle: String? = null, modifier: Modifier = Modifier) {
    Column(modifier.padding(horizontal = 24.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.headlineLarge)
        if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(4.dp))
        Box(Modifier.width(36.dp).height(3.dp).background(Shu))
    }
}

@Composable
fun PaperPreview(
    scene: WallpaperScene, now: ZonedDateTime, modifier: Modifier = Modifier,
    surface: WallpaperSurface = WallpaperSurface.PREVIEW,
    accessible: Boolean = true, animateLastCrease: Boolean = false,
    renderWidth: Int = 720, renderHeight: Int = 1120, onUnfolded: () -> Unit = {},
) {
    val context = LocalContext.current
    val inspecting = LocalInspectionMode.current
    val minute = if (scene.clock.layout == com.orihon.core.ClockLayout.NONE) 0 else now.toEpochSecond() / 60
    val inspectionBitmap = if (inspecting) remember(scene, minute, surface, renderWidth, renderHeight) {
        WallpaperRenderer(context).use { it.renderBitmap(renderWidth, renderHeight, scene, now, surface) }
    } else null
    val frame by rememberUpdatedState(Triple(scene, minute, surface))
    val time by rememberUpdatedState(now)
    val bitmap by produceState<Bitmap?>(null, context, scene.subjectAssetPath, renderWidth, renderHeight) {
        if (!inspecting) WallpaperRenderer(context).use { renderer ->
            snapshotFlow { frame }.collect { (currentScene, _, currentSurface) ->
                val currentTime = time
                value = withContext(Dispatchers.Default) {
                    renderer.renderBitmap(renderWidth, renderHeight, currentScene, currentTime, currentSurface)
                }
            }
        }
    }
    val description = listOf(scene.name, scene.fieldNote).filter { it.isNotBlank() }.joinToString(". ")
    val semantics = if (accessible) Modifier.semantics { contentDescription = description } else Modifier
    Box(modifier.background(if (scene.dark) Sumi else Kozo).then(semantics)) {
        (inspectionBitmap ?: bitmap)?.let {
            key(scene.subjectAssetPath) { UnfoldImage(it, animateLastCrease && !inspecting, onUnfolded) }
        }
    }
}

/** The right leaf turns on the binding. The artwork joins into one image at rest. */
@Composable
private fun BoxScope.UnfoldImage(bitmap: Bitmap, animate: Boolean, onUnfolded: () -> Unit) {
    var completed by rememberSaveable { mutableStateOf(false) }
    val progress = remember { Animatable(0f) }
    val finish by rememberUpdatedState(onUnfolded)
    val hasMotion = ValueAnimator.areAnimatorsEnabled()
    LaunchedEffect(animate) {
        if (animate && !completed) {
            val duration = if (hasMotion) UnfoldMillis else PaperFadeMillis
            progress.animateTo(1f, tween(duration, easing = FoldEase))
            completed = true
            finish()
        }
    }
    if (!animate || completed || !hasMotion) {
        Image(bitmap.asImageBitmap(), null, Modifier.fillMaxSize().graphicsLayer {
            alpha = if (!animate || completed) 1f else progress.value
        }, contentScale = ContentScale.Fit)
    } else {
        val left = remember { GenericShape { size, _ ->
            addRect(androidx.compose.ui.geometry.Rect(0f, 0f, size.width / 2, size.height))
        } }
        val right = remember { GenericShape { size, _ ->
            addRect(androidx.compose.ui.geometry.Rect(size.width / 2, 0f, size.width, size.height))
        } }
        Image(bitmap.asImageBitmap(), null, Modifier.fillMaxSize().graphicsLayer {
            shape = left
            clip = true
        }, contentScale = ContentScale.Fit)
        Image(bitmap.asImageBitmap(), null, Modifier.fillMaxSize().graphicsLayer {
            shape = right
            clip = true
            transformOrigin = TransformOrigin(.5f, .5f)
            rotationY = 86f * (1f - progress.value)
            cameraDistance = 28f * density
        }.drawWithContent {
            drawContent()
            drawRect(Contact.copy(alpha = .4f * (1f - progress.value)))
        }, contentScale = ContentScale.Fit)
        Box(Modifier.align(Alignment.Center).fillMaxHeight().width(2.dp).graphicsLayer {
            alpha = 1f - progress.value
        }.crease(vertical = true))
    }
}

fun FoldContent.accessibilityLabel(): String = listOf(displayName, note).filter { it.isNotBlank() }.joinToString(". ")

private val thumbnails = object : LruCache<String, Bitmap>(6 * 1024 * 1024) {
    override fun sizeOf(key: String, value: Bitmap): Int = value.allocationByteCount
}
private val thumbnailDecoder = Dispatchers.IO.limitedParallelism(2)

@Composable
fun FoldThumbnail(entry: FoldContent?, modifier: Modifier = Modifier, accessible: Boolean = true) {
    val context = LocalContext.current
    val inspecting = LocalInspectionMode.current
    val path = entry?.takeIf { it.artAvailable }?.assetPath()
    val inspectionBitmap = if (inspecting) remember(path) { path?.let {
        openSubject(context.assets.open(it), BuildConfig.ART_KEY).use { input -> BitmapFactory.decodeStream(input, null, BitmapFactory.Options().apply { inSampleSize = 4 }) }
    } } else null
    val bitmap by produceState<Bitmap?>(path?.let(thumbnails::get), path) {
        if (!inspecting) value = path?.let { asset ->
            withContext(thumbnailDecoder) {
                thumbnails[asset] ?: runCatching {
                    openSubject(context.assets.open(asset), BuildConfig.ART_KEY).use { input ->
                        BitmapFactory.decodeStream(input, null, BitmapFactory.Options().apply { inSampleSize = 4 })
                    }
                }.getOrNull()?.also { thumbnails.put(asset, it) }
            }
        }
    }
    Box(modifier.clearAndSetSemantics {
        if (accessible && entry != null) contentDescription = entry.accessibilityLabel()
    }) {
        (inspectionBitmap ?: bitmap)?.let { Image(it.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit,
            colorFilter = ColorFilter.colorMatrix(ColorMatrix(WallpaperRenderer.PAPER_MATRIX))) }
    }
}

@Composable
fun SettingSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Eyebrow(title)
        content()
        Spacer(Modifier.height(4.dp))
        Box(Modifier.fillMaxWidth().height(2.dp).crease())
    }
}

@Composable
fun ChoiceRow(choices: List<String>, selected: Int, onSelect: (Int) -> Unit, enabled: Boolean = true, wrap: Boolean = true) {
    val content: @Composable () -> Unit = {
        choices.forEachIndexed { index, text ->
            val active = index == selected
            Box(Modifier.heightIn(min = 48.dp)
                .paper(if (active) Washi else Leaf, PaperLevel.STOCK, grain = false)
                .selectable(active, enabled = enabled, role = Role.RadioButton, onClick = { onSelect(index) })
                .padding(horizontal = 13.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
                Text(text, color = if (active) Kozo else if (enabled) Ink else Ink.copy(alpha = .65f), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
    if (wrap) {
        FlowRow(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)) { content() }
    } else {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)) { content() }
    }
}

@Composable
fun SwitchRow(title: String, detail: String? = null, checked: Boolean, onChange: (Boolean) -> Unit, enabled: Boolean = true) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp)
        .toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onChange)
        .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (detail != null) Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Box(Modifier.size(46.dp, 26.dp).paper(if (checked) Ink else Washi, PaperLevel.STOCK, grain = false)
            .padding(3.dp), contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart) {
            Box(Modifier.size(19.dp, 20.dp).paper(Leaf, folded = true, grain = false))
        }
    }
}
