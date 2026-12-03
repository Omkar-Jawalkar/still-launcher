package dev.local.still.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.local.still.domain.ThemeId

/** Everything that differs between themes. Kept to colors, type and a few words: no images, no animation cost. */
data class Look(
    val id: ThemeId,
    val bg: Color,
    val ink: Color,
    val dim: Color,
    val faint: Color,
    val accent: Color,
    val surface: Color,
    val light: Boolean,
    val font: FontFamily,
    val clockWeight: FontWeight,
    val bodyWeight: FontWeight,
    val letterSpacing: TextUnit,
    val datePattern: String,
    val dateLocale: java.util.Locale?,
    val searchHint: String,
    val pauseTitle: String,
    val blockTitle: String,
    val glow: Boolean = false,
    val cursor: Boolean = false,
    val label: (String) -> String = { it },
)

val Looks: Map<ThemeId, Look> = mapOf(
    ThemeId.DEFAULT to Look(
        ThemeId.DEFAULT, bg = Color.Black, ink = Color.White, dim = Color(0xFF8A8A8A), faint = Color(0xFF555555),
        accent = Color.White, surface = Color(0xFF151515), light = false, font = FontFamily.Default,
        clockWeight = FontWeight.Thin, bodyWeight = FontWeight.Light, letterSpacing = 0.sp,
        datePattern = "EEEE, d MMMM", dateLocale = null,
        searchHint = "search", pauseTitle = "Breathe.", blockTitle = "Limit reached.",
    ),
    // Washi paper, sumi ink, one vermilion seal colour, serif type (Noto Serif CJK on device).
    ThemeId.JAPANESE to Look(
        ThemeId.JAPANESE, bg = Color(0xFFF3EEE4), ink = Color(0xFF1B1B1B), dim = Color(0xFF6E675E), faint = Color(0xFFA39B8F),
        accent = Color(0xFFB7282E), surface = Color(0xFFE9E2D5), light = true, font = FontFamily.Serif,
        clockWeight = FontWeight.Light, bodyWeight = FontWeight.Normal, letterSpacing = 1.sp,
        datePattern = "M月d日 EEEE", dateLocale = java.util.Locale.JAPAN,
        searchHint = "search · 検索", pauseTitle = "一息。\nBreathe.", blockTitle = "止。\nEnough.",
    ),
    // Dark indigo, neon cyan with a magenta accent, wide uppercase type, soft glow on the clock.
    ThemeId.TECHNO to Look(
        ThemeId.TECHNO, bg = Color(0xFF07070F), ink = Color(0xFF7DF9FF), dim = Color(0xFF3FA7B5), faint = Color(0xFF2A5A66),
        accent = Color(0xFFFF2BD6), surface = Color(0xFF12122A), light = false, font = FontFamily.SansSerif,
        clockWeight = FontWeight.ExtraLight, bodyWeight = FontWeight.Light, letterSpacing = 4.sp,
        datePattern = "EEE · dd.MM.yyyy", dateLocale = null,
        searchHint = "SEARCH", pauseTitle = "SYNC…", blockTitle = "OVERLOAD", glow = true,
        label = { it.uppercase() },
    ),
    // Terminal: phosphor green monospace, prompt-style labels, blinking cursor.
    ThemeId.HACKER to Look(
        ThemeId.HACKER, bg = Color.Black, ink = Color(0xFF39FF6A), dim = Color(0xFF22A845), faint = Color(0xFF14602A),
        accent = Color(0xFF39FF6A), surface = Color(0xFF041A0A), light = false, font = FontFamily.Monospace,
        clockWeight = FontWeight.Normal, bodyWeight = FontWeight.Normal, letterSpacing = 0.sp,
        datePattern = "yyyy-MM-dd EEE", dateLocale = java.util.Locale.US,
        searchHint = "$ find _", pauseTitle = "> sleep 5", blockTitle = "> DENIED_", cursor = true,
        label = { "> " + it.lowercase() },
    ),
)

val LocalLook = staticCompositionLocalOf { Looks.getValue(ThemeId.DEFAULT) }

val Ink: Color @Composable @ReadOnlyComposable get() = LocalLook.current.ink
val Dim: Color @Composable @ReadOnlyComposable get() = LocalLook.current.dim
val Faint: Color @Composable @ReadOnlyComposable get() = LocalLook.current.faint
val Accent: Color @Composable @ReadOnlyComposable get() = LocalLook.current.accent

@Composable
fun StillTheme(look: Look, content: @Composable () -> Unit) {
    val scheme = if (look.light)
        lightColorScheme(background = look.bg, surface = look.surface, primary = look.ink, onPrimary = look.bg,
            onBackground = look.ink, onSurface = look.ink, surfaceContainer = look.surface)
    else
        darkColorScheme(background = look.bg, surface = look.surface, primary = look.ink, onPrimary = look.bg,
            onBackground = look.ink, onSurface = look.ink, surfaceContainer = look.surface)
    MaterialTheme(colorScheme = scheme) {
        CompositionLocalProvider(LocalLook provides look, LocalContentColor provides look.ink) {
            // Replace (not merge) Material's body style: its fixed 24sp lineHeight made wrapped large text overlap.
            CompositionLocalProvider(
                LocalTextStyle provides TextStyle(fontFamily = look.font, letterSpacing = look.letterSpacing, color = look.ink),
                content = content,
            )
        }
    }
}

/** Clock glow for Techno; no-op elsewhere. */
@Composable
fun glowStyle(): TextStyle {
    val l = LocalLook.current
    return if (l.glow) TextStyle(shadow = Shadow(l.ink.copy(alpha = 0.6f), Offset.Zero, blurRadius = 24f)) else TextStyle()
}

/** A tappable line of text: the only "button" style in the launcher. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TextItem(
    text: String,
    modifier: Modifier = Modifier,
    size: TextUnit = 20.sp,
    color: Color = Ink,
    weight: FontWeight = LocalLook.current.bodyWeight,
    style: TextStyle = TextStyle(),
    onLongClick: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) = Text(
    text = text,
    fontSize = size,
    fontWeight = weight,
    color = color,
    style = LocalTextStyle.current.merge(style),
    modifier = modifier
        .fillMaxWidth()
        .then(
            if (onClick != null || onLongClick != null)
                Modifier.combinedClickable(onClick = { onClick?.invoke() }, onLongClick = onLongClick)
            else Modifier
        )
        .padding(vertical = 10.dp),
)

@Composable
fun Header(text: String) = Text(
    text.uppercase(), color = Faint, fontSize = 12.sp, letterSpacing = 2.sp,
    modifier = Modifier.padding(top = 28.dp, bottom = 4.dp),
)
