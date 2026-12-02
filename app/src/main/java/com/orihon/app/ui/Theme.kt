package com.orihon.app.ui

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.sp
import com.orihon.app.R

val Kozo = Color(0xFFF2EDE4)
val Washi = Color(0xFFD9D2C5)
val Sumi = Color(0xFF16130F)
val Ink = Color(0xFF2A2622)
val Bone = Color(0xFFE8E1D4)
val Shu = Color(0xFFC8442F)
val DisplayFont = FontFamily(Font(R.font.fraunces_italic, FontWeight.Light, FontStyle.Italic), Font(R.font.fraunces, FontWeight.Light))
val LabelFont = FontFamily(Font(R.font.instrument_sans))

@Composable
fun OrihonTheme(dark: Boolean, content: @Composable () -> Unit) {
    val scheme = if (dark) darkColorScheme(primary = Bone, onPrimary = Ink, background = Sumi, onBackground = Bone,
        surface = Sumi, onSurface = Bone, surfaceVariant = Ink, onSurfaceVariant = Washi,
        secondary = Bone, secondaryContainer = Ink, onSecondaryContainer = Bone, outline = Washi.copy(alpha = .35f),
        error = Bone, onError = Sumi)
    else lightColorScheme(primary = Ink, onPrimary = Kozo, background = Kozo, onBackground = Ink,
        surface = Kozo, onSurface = Ink, surfaceVariant = Washi, onSurfaceVariant = Ink,
        secondary = Ink, secondaryContainer = Washi, onSecondaryContainer = Ink, outline = Ink.copy(alpha = .3f),
        error = Ink, onError = Kozo)
    MaterialTheme(colorScheme = scheme, typography = Typography(
        displayLarge = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Light, fontStyle = FontStyle.Italic, fontSize = 48.sp, lineHeight = 54.sp),
        headlineLarge = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Light, fontStyle = FontStyle.Italic, fontSize = 36.sp, lineHeight = 42.sp),
        headlineMedium = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Light, fontStyle = FontStyle.Italic, fontSize = 28.sp, lineHeight = 34.sp),
        titleLarge = TextStyle(fontFamily = LabelFont, fontSize = 20.sp, lineHeight = 27.sp),
        titleMedium = TextStyle(fontFamily = LabelFont, fontSize = 16.sp, lineHeight = 23.sp, fontWeight = FontWeight.Medium),
        bodyLarge = TextStyle(fontFamily = LabelFont, fontSize = 16.sp, lineHeight = 24.sp),
        bodyMedium = TextStyle(fontFamily = LabelFont, fontSize = 14.sp, lineHeight = 21.sp),
        bodySmall = TextStyle(fontFamily = LabelFont, fontSize = 12.sp, lineHeight = 18.sp),
        labelLarge = TextStyle(fontFamily = LabelFont, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
        labelMedium = TextStyle(fontFamily = LabelFont, fontSize = 12.sp, lineHeight = 17.sp, letterSpacing = 1.8.sp),
        labelSmall = TextStyle(fontFamily = LabelFont, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 1.8.sp),
    ), content = content)
}
