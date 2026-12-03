package dev.local.still.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Dim = Color(0xFF8A8A8A)
val Faint = Color(0xFF555555)

@Composable
fun StillTheme(content: @Composable () -> Unit) = MaterialTheme(
    colorScheme = darkColorScheme(
        background = Color.Black, surface = Color(0xFF111111), primary = Color.White,
        onPrimary = Color.Black, onBackground = Color.White, onSurface = Color.White,
    ),
    content = content,
)

/** A tappable line of text: the only "button" style in the launcher. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TextItem(
    text: String,
    modifier: Modifier = Modifier,
    size: TextUnit = 20.sp,
    color: Color = Color.White,
    weight: FontWeight = FontWeight.Light,
    onLongClick: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) = Text(
    text = text,
    fontSize = size,
    fontWeight = weight,
    color = color,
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
