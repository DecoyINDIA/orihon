package com.orihon.app.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.orihon.app.data.FoldContent
import com.orihon.app.data.OrihonRepository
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
fun PageHeader(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(modifier.padding(horizontal = 24.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Eyebrow(subtitle)
        Text(title, style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(4.dp))
        Box(Modifier.width(36.dp).height(3.dp).background(Shu))
    }
}

@Composable
fun PaperPreview(scene: WallpaperScene, now: ZonedDateTime, modifier: Modifier = Modifier,
                 surface: WallpaperSurface = WallpaperSurface.PREVIEW) {
    val context = LocalContext.current
    val inspecting = LocalInspectionMode.current
    val inspectionBitmap = if (inspecting) remember(scene, now.toEpochSecond() / 60, surface) {
        WallpaperRenderer(context).use { it.renderBitmap(720, 1120, scene, now, surface) }
    } else null
    val bitmap by produceState<Bitmap?>(null, scene, now.toEpochSecond() / 60, surface) {
        if (!inspecting) value = withContext(Dispatchers.Default) {
            WallpaperRenderer(context).use { it.renderBitmap(720, 1120, scene, now, surface) }
        }
    }
    val description = listOf(scene.name, scene.fieldNote).filter { it.isNotBlank() }.joinToString(". ")
    Box(modifier.clip(RoundedCornerShape(4.dp)).background(if (scene.dark) Sumi else Kozo)
        .semantics { contentDescription = description }) {
        (inspectionBitmap ?: bitmap)?.let { Image(it.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit) }
    }
}

@Composable
fun FoldThumbnail(entry: FoldContent?, dark: Boolean, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val inspecting = LocalInspectionMode.current
    val path = entry?.takeIf { it.artAvailable }?.assetPath(if (dark) "dark" else "light")
    val inspectionBitmap = if (inspecting) remember(path) { path?.let {
        context.assets.open(it).use { input -> BitmapFactory.decodeStream(input, null, BitmapFactory.Options().apply { inSampleSize = 4 }) }
    } } else null
    val bitmap by produceState<Bitmap?>(null, path) {
        value = path?.let {
            withContext(Dispatchers.IO) { runCatching {
                context.assets.open(it).use { input -> BitmapFactory.decodeStream(input, null, BitmapFactory.Options().apply { inSampleSize = 4 }) }
            }.getOrNull() }
        }
    }
    Box(modifier.background(if (dark) Sumi else Kozo)) {
        (inspectionBitmap ?: bitmap)?.let { Image(it.asImageBitmap(), entry?.fold?.name, Modifier.fillMaxSize(), contentScale = ContentScale.Fit) }
    }
}

@Composable
fun SettingSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Eyebrow(title)
        content()
        Spacer(Modifier.height(4.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = .35f))
    }
}

@Composable
fun ChoiceRow(choices: List<String>, selected: Int, onSelect: (Int) -> Unit, enabled: Boolean = true) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        choices.forEachIndexed { i, text ->
            FilterChip(selected = i == selected, onClick = { onSelect(i) }, label = { Text(text) }, enabled = enabled)
        }
    }
}

@Composable
fun SwitchRow(title: String, detail: String? = null, checked: Boolean, onChange: (Boolean) -> Unit, enabled: Boolean = true) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (detail != null) Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onChange, enabled = enabled)
    }
}
