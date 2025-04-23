package com.davidlukash.bankapp.legacy.ui.category

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.davidlukash.bankapp.isDarkTheme
import com.davidlukash.bankapp.isLight

val Red: Color = Color(0xFFE57373)

@Composable
fun getSpecificRed() = if (LocalContentColor.current.isLight) Color(0xFFE57373) else Color(220, 20, 60)

val DarkRed = Color(0xFFC62828)
val LightRed = Color(0xFFFFCDD2)

val Green: Color = Color(0xFF388E3C)

@Composable
fun getSpecificGreen() = if (LocalContentColor.current.isLight) Color(0xFF81C784) else Color(0xFF388E3C)

val DarkGreen = Color(0xFF2E7D32)
val LightGreen = Color(0xFFC8E6C9)

val Blue = Color(0xFF64B5F6)
val DarkBlue = Color(0xFF1565C0)
val LightBlue = Color(0xFFBBDEFB)

val Yellow = Color(0xFFFFF176)

val Magenta = Color(0xFFEA80FC)
val DarkMagenta = Color(0xFF9C27B0)
val LightMagenta = Color(0xFFF8BBD0)

val Orange = Color(0xFFFFB74D)
val DarkOrange = Color(0xFFF57C00)
val LightOrange = Color(0xFFFFE0B2)

val Purple = Color(0xFF9575CD)
val DarkPurple = Color(0xFF673AB7)
val LightPurple = Color(0xFFE1BEE7)

val Brown = Color(0xFF8D6E63)
val DarkBrown = Color(0xFF6D4C41)
val LightBrown = Color(0xFFD7CCC8)

val Gray = Color(0xFFBDBDBD)
val DarkGray = Color(0xFF757575)

val predefinedColors = listOf(
    Red, DarkRed, LightRed,
    Green, DarkGreen, LightGreen,
    Blue, DarkBlue, LightBlue,
    Yellow,
    Magenta, DarkMagenta, LightMagenta,
    Orange, DarkOrange, LightOrange,
    Purple, DarkPurple, LightPurple,
    Brown, DarkBrown, LightBrown,
    Gray, DarkGray
)

@Composable
fun ColorSurface(selectedColor: Color, color: Color, onColorSelected: (Color) -> Unit) {
    Box(modifier = Modifier.padding(2.dp)) {
        Surface(
            modifier = Modifier
                .size(40.dp)
                .clickable { onColorSelected(color) }
                .aspectRatio(1f),
            color = color,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(
                2.dp, if (color == selectedColor) {
                    LocalContentColor.current
                } else
                    Color.Transparent
            )
        ) {}
    }
}

@Composable
fun SimpleColorPicker(selectedColor: Color, onColorSelected: (Color) -> Unit) {
    val colors = predefinedColors

    LazyVerticalGrid(
        columns = GridCells.Adaptive(40.dp),
        modifier = Modifier.padding(16.dp),
    ) {
        items(colors.size) { index ->
            val color = colors[index]
            ColorSurface(selectedColor = selectedColor, color = color, onColorSelected = onColorSelected)
        }
    }
}