package com.davidlukash.bankapp

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val Red = Color(0xFFFF0000)
val DarkRed = Color(0xFF8B0000)
val LightRed = Color(0xFFFFA07A)

val Green = Color(0xFF00FF00)
val DarkGreen = Color(0xFF006400)
val LightGreen = Color(0xFF90EE90)

val Blue = Color(0xFF0000FF)
val DarkBlue = Color(0xFF00008B)
val LightBlue = Color(0xFFADD8E6)

val Yellow = Color(0xFFFFFF00)

val Magenta = Color(0xFFFF00FF)
val DarkMagenta = Color(0xFF8B008B)
val LightMagenta = Color(0xFFFF77FF)

val Orange = Color(0xFFFFA500)
val DarkOrange = Color(0xFFFF8C00)
val LightOrange = Color(0xFFFFE4B5)

val Purple = Color(0xFF800080)
val DarkPurple = Color(0xFF4B0082)
val LightPurple = Color(0xFFDDA0DD)

val Brown = Color(0xFFA52A2A)
val DarkBrown = Color(0xFF5C4033)
val LightBrown = Color(0xFFD2B48C)

val Gray = Color(0xFF808080)
val DarkGray = Color(0xFF505050)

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
fun SimpleColorPicker(selectedColor: Color, onColorSelected: (Color) -> Unit) {
    val colors = predefinedColors

    LazyVerticalGrid(
        columns = GridCells.Adaptive(40.dp),
        modifier = Modifier.padding(16.dp),
    ) {
        items(colors.size) { index ->
            val color = colors[index]
            Box(modifier = Modifier.padding(2.dp)) {
                Surface(
                    modifier = Modifier
                        .size(40.dp)
                        .clickable { onColorSelected(color) }
                        .aspectRatio(1f),
                    color = color,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(2.dp, if (color == selectedColor) Color.Black else Color.Transparent)
                ) {}
            }
        }
    }
}