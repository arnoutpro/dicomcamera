package nl.dicomcamera.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import nl.dicomcamera.app.R

/**
 * Flat design language: white canvas, deep teal CTAs, solid color blocks and 1 px lines.
 * No tints, shadows or gradients; square corners.
 * Typography: Plus Jakarta Sans + IBM Plex Mono for IDs / UIDs.
 */
object DicomColors {
    /**
     * Light / dark switch. Snapshot state, so any composable that reads a color below
     * recomposes when the theme flips. Set by [DicomCameraTheme] via [applyTheme].
     */
    private var dark by mutableStateOf(false)

    fun applyTheme(isDark: Boolean) {
        if (dark != isDark) dark = isDark
    }

    val isDark: Boolean get() = dark

    private fun pick(light: Long, darkValue: Long): Color =
        Color(if (dark) darkValue else light)

    /** Page canvas. */
    val Linen get() = pick(0xFFFFFFFF, 0xFF0B1220)
    /** Primary text / strong lines. */
    val Ink get() = pick(0xFF0F172A, 0xFFE6EDF3)

    /** Flat chrome for top / bottom bars (same as the canvas). */
    val Chrome get() = Linen

    /** Primary fill (buttons, selected states) and accent text. White text on light, dark text on dark. */
    val Forest get() = pick(0xFF0F766E, 0xFF2DD4BF)
    /** Secondary accent: link text and secondary fills. */
    val ForestMid get() = pick(0xFF0D9488, 0xFF5EEAD4)
    /** Bright turquoise signal; same in both modes. */
    val Teal = Color(0xFF2DD4BF)
    val TealSoft = Color(0x332DD4BF)
    val Emerald = Color(0xFF5EEAD4)

    val Slate950 = Color(0xFF0B1220)
    val Slate900 = Color(0xFF0F172A)
    val Slate800 = Color(0xFF1E293B)
    val Slate700 get() = pick(0xFF334155, 0xFFB4C0D0)
    val Slate500 get() = pick(0xFF64748B, 0xFF9AA8BC)
    val Slate400 get() = pick(0xFF94A3B8, 0xFF64748B)

    val Gold = Color(0xFFD4A017)
    val GoldInk = Color(0xFF8A6A0A)
    val GoldSoft = Color(0x33D4A017)

    /** Solid lab-banner amber and its text. */
    val Amber get() = pick(0xFFFBF1D0, 0xFF3A2E0A)
    val AmberInk get() = pick(0xFF6B4F00, 0xFFF5D77A)

    /** Surface of lists, panels and fields (white on light, canvas navy on dark). */
    val White get() = pick(0xFFFFFFFF, 0xFF0B1220)
    val Panel get() = White
    /** Text and icons on a solid [Forest] / [Rose] fill. */
    val OnFill get() = pick(0xFFFFFFFF, 0xFF0B1220)
    /** Always-dark backdrop for camera and full-screen media previews. */
    val Viewfinder = Color(0xFF0B1220)

    val Hairline get() = pick(0xFFD7E0E0, 0xFF26334A)
    val Rose get() = pick(0xFFBE123C, 0xFFFB7185)
    val RoseSoft = Color(0x22BE123C)

    /** Readable content color for [background]: dark ink on bright fills, white on deep ones. */
    fun onColor(background: Color): Color {
        val r = background.red
        val g = background.green
        val b = background.blue
        val luminance = 0.2126f * r + 0.7152f * g + 0.0722f * b
        return if (luminance > 0.55f) Color(0xFF0B1220) else Color(0xFFFFFFFF)
    }
}

object DicomType {
    val Sans = FontFamily(
        Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
        Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
        Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
        Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
        Font(R.font.plus_jakarta_sans_extrabold, FontWeight.ExtraBold),
        Font(R.font.plus_jakarta_sans_extrabold, FontWeight.Black),
    )
    /** Brand wordmark — Sansation (OFL). Bold ≈ 700 for “Arnout.pro”. */
    val Brand = FontFamily(
        Font(R.font.sansation_regular, FontWeight.Normal),
        Font(R.font.sansation_bold, FontWeight.Bold),
        Font(R.font.sansation_bold, FontWeight.W700),
    )
    val Mono = FontFamily(
        Font(R.font.ibm_plex_mono_medium, FontWeight.Medium),
        Font(R.font.ibm_plex_mono_medium, FontWeight.Bold),
    )
}

object DicomShapes {
    private val Square = RoundedCornerShape(0.dp)
    val Panel = Square
    val Control = Square
    val Chip = Square
    val Thumb = Square
    val Search = Square
}

private fun dicomColorScheme(dark: Boolean): ColorScheme {
    val base = if (dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = DicomColors.Forest,
        onPrimary = DicomColors.OnFill,
        secondary = DicomColors.Teal,
        onSecondary = DicomColors.Viewfinder,
        tertiary = DicomColors.Gold,
        onTertiary = DicomColors.Viewfinder,
        background = DicomColors.Linen,
        onBackground = DicomColors.Ink,
        surface = DicomColors.Panel,
        onSurface = DicomColors.Ink,
        surfaceVariant = if (dark) Color(0xFF111B2E) else Color(0xFFF1F5F5),
        onSurfaceVariant = DicomColors.Slate700,
        outline = DicomColors.Hairline,
        error = DicomColors.Rose,
    )
}

private fun dicomTypography() = Typography(
    displaySmall = TextStyle(
        fontFamily = DicomType.Sans,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 28.sp,
        letterSpacing = (-0.6).sp,
        color = DicomColors.Ink,
    ),
    headlineSmall = TextStyle(
        fontFamily = DicomType.Sans,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 22.sp,
        letterSpacing = (-0.4).sp,
        color = DicomColors.Ink,
    ),
    titleLarge = TextStyle(
        fontFamily = DicomType.Sans,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 20.sp,
        letterSpacing = (-0.3).sp,
        color = DicomColors.Ink,
    ),
    titleMedium = TextStyle(
        fontFamily = DicomType.Sans,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        letterSpacing = (-0.2).sp,
        color = DicomColors.Ink,
    ),
    titleSmall = TextStyle(
        fontFamily = DicomType.Sans,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        letterSpacing = (-0.1).sp,
        color = DicomColors.Ink,
    ),
    bodyLarge = TextStyle(
        fontFamily = DicomType.Sans,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        letterSpacing = (-0.1).sp,
        color = DicomColors.Ink,
    ),
    bodyMedium = TextStyle(
        fontFamily = DicomType.Sans,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        color = DicomColors.Ink,
    ),
    bodySmall = TextStyle(
        fontFamily = DicomType.Sans,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        color = DicomColors.Slate700,
    ),
    labelLarge = TextStyle(
        fontFamily = DicomType.Sans,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 12.sp,
        letterSpacing = 0.6.sp,
        color = DicomColors.Ink,
    ),
    labelMedium = TextStyle(
        fontFamily = DicomType.Sans,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        letterSpacing = 0.8.sp,
        color = DicomColors.Slate500,
    ),
    labelSmall = TextStyle(
        fontFamily = DicomType.Sans,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        letterSpacing = 0.6.sp,
        color = DicomColors.Slate500,
    ),
)

private val DicomMaterialShapes = Shapes(
    extraSmall = RoundedCornerShape(0.dp),
    small = RoundedCornerShape(0.dp),
    medium = RoundedCornerShape(0.dp),
    large = RoundedCornerShape(0.dp),
    extraLarge = RoundedCornerShape(0.dp),
)

/**
 * @param darkTheme true for the dark palette. Callers resolve System / Light / Dark
 * (see [nl.dicomcamera.app.settings.ThemeMode]) before passing it in.
 */
@Composable
fun DicomCameraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    // Must run before any child reads a DicomColors value.
    DicomColors.applyTheme(darkTheme)
    val typography = remember(darkTheme) { dicomTypography() }
    val scheme = remember(darkTheme) { dicomColorScheme(darkTheme) }
    MaterialTheme(
        colorScheme = scheme,
        typography = typography,
        shapes = DicomMaterialShapes,
        content = content,
    )
}
