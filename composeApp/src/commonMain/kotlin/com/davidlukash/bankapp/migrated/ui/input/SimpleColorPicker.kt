package com.davidlukash.bankapp.migrated.ui.input

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import com.davidlukash.bankapp.isLight


@Composable
fun getSpecificRed() = if (LocalContentColor.current.isLight) Color(0xFFE57373) else Color(220, 20, 60)

@Composable
fun getSpecificGreen() = if (LocalContentColor.current.isLight) Color(0xFF81C784) else Color(0xFF388E3C)

// Red
val RedLight = Color(255, 205, 210)
val Red = Color(244, 67, 54)
val RedDark = Color(183, 28, 28)

// Orange
val OrangeLight = Color(255, 224, 178)
val Orange = Color(255, 152, 0)
val OrangeDark = Color(230, 81, 0)

// Amber
val AmberLight = Color(255, 236, 179)
val Amber = Color(255, 193, 7)
val AmberDark = Color(255, 143, 0)

// Yellow
val YellowLight = Color(255, 249, 196)
val Yellow = Color(255, 235, 59)
val YellowDark = Color(253, 216, 53)

// Lime
val LimeLight = Color(240, 244, 195)
val Lime = Color(205, 220, 57)
val LimeDark = Color(192, 202, 51)

// Green
val GreenLight = Color(200, 230, 201)
val Green = Color(76, 175, 80)
val GreenDark = Color(46, 125, 50)

// Teal
val TealLight = Color(178, 223, 219)
val Teal = Color(0, 150, 136)
val TealDark = Color(0, 105, 92)

// Cyan
val CyanLight = Color(178, 235, 242)
val Cyan = Color(0, 188, 212)
val CyanDark = Color(0, 131, 143)

// LightBlue
val LightBlueLight = Color(179, 229, 252)
val LightBlue = Color(3, 169, 244)
val LightBlueDark = Color(1, 87, 155)

// Blue
val BlueLight = Color(187, 222, 251)
val Blue = Color(33, 150, 243)
val BlueDark = Color(13, 71, 161)

// Indigo
val IndigoLight = Color(197, 202, 233)
val Indigo = Color(63, 81, 181)
val IndigoDark = Color(26, 35, 126)

// Purple
val PurpleLight = Color(225, 190, 231)
val Purple = Color(156, 39, 176)
val PurpleDark = Color(74, 20, 140)

// DeepPurple
val DeepPurpleLight = Color(209, 196, 233)
val DeepPurple = Color(103, 58, 183)
val DeepPurpleDark = Color(49, 27, 146)

// Pink
val PinkLight = Color(248, 187, 208)
val Pink = Color(233, 30, 99)
val PinkDark = Color(136, 14, 79)

// Brown
val BrownLight = Color(215, 204, 200)
val Brown = Color(121, 85, 72)
val BrownDark = Color(62, 39, 35)

// Grey
val GreyLight = Color(238, 238, 238)
val Grey = Color(158, 158, 158)
val GreyDark = Color(66, 66, 66)

// BlueGrey
val BlueGreyLight = Color(207, 216, 220)
val BlueGrey = Color(96, 125, 139)
val BlueGreyDark = Color(38, 50, 56)

// Chartreuse
val ChartreuseLight = Color(223, 255, 128)
val Chartreuse = Color(127, 255, 0)
val ChartreuseDark = Color(102, 187, 106)

// Coral
val CoralLight = Color(255, 204, 188)
val Coral = Color(255, 127, 80)
val CoralDark = Color(230, 74, 25)

// Mint
val MintLight = Color(204, 255, 229)
val Mint = Color(152, 251, 152)
val MintDark = Color(102, 187, 106)

// Salmon
val SalmonLight = Color(255, 160, 160)
val Salmon = Color(250, 128, 114)
val SalmonDark = Color(198, 40, 40)

// Olive
val OliveLight = Color(215, 230, 164)
val Olive = Color(128, 128, 0)
val OliveDark = Color(85, 107, 47)

// SkyBlue
val SkyBlueLight = Color(200, 230, 255)
val SkyBlue = Color(135, 206, 235)
val SkyBlueDark = Color(70, 130, 180)

// Aqua
val AquaLight = Color(224, 255, 255)
val Aqua = Color(0, 255, 255)
val AquaDark = Color(0, 139, 139)

// Lavender
val LavenderLight = Color(230, 230, 250)
val Lavender = Color(181, 126, 220)
val LavenderDark = Color(148, 0, 211)

// Rose
val RoseLight = Color(255, 228, 225)
val Rose = Color(255, 102, 204)
val RoseDark = Color(199, 21, 133)

// Maroon
val MaroonLight = Color(200, 150, 150)
val Maroon = Color(128, 0, 0)
val MaroonDark = Color(74, 20, 20)

// Navy
val NavyLight = Color(100, 149, 237)
val Navy = Color(0, 0, 128)
val NavyDark = Color(0, 0, 90)

// Gold
val GoldLight = Color(255, 249, 196)
val Gold = Color(255, 215, 0)
val GoldDark = Color(204, 173, 0)

// Bronze
val BronzeLight = Color(222, 184, 135)
val Bronze = Color(205, 127, 50)
val BronzeDark = Color(139, 69, 19)

// Silver
val SilverLight = Color(230, 230, 230)
val Silver = Color(192, 192, 192)
val SilverDark = Color(128, 128, 128)

// Forest
val ForestLight = Color(144, 238, 144)
val Forest = Color(34, 139, 34)
val ForestDark = Color(0, 100, 0)

// Slate
val SlateLight = Color(176, 196, 222)
val Slate = Color(112, 128, 144)
val SlateDark = Color(47, 79, 79)

val predefinedColors = listOf(
    RedLight, Red, RedDark,
    OrangeLight, Orange, OrangeDark,
    AmberLight, Amber, AmberDark,
    YellowLight, Yellow, YellowDark,
    LimeLight, Lime, LimeDark,
    GreenLight, Green, GreenDark,
    TealLight, Teal, TealDark,
    CyanLight, Cyan, CyanDark,
    LightBlueLight, LightBlue, LightBlueDark,
    BlueLight, Blue, BlueDark,
    IndigoLight, Indigo, IndigoDark,
    PurpleLight, Purple, PurpleDark,
    DeepPurpleLight, DeepPurple, DeepPurpleDark,
    PinkLight, Pink, PinkDark,
    BrownLight, Brown, BrownDark,
    GreyLight, Grey, GreyDark,
    BlueGreyLight, BlueGrey, BlueGreyDark,
    ChartreuseLight, Chartreuse, ChartreuseDark,
    CoralLight, Coral, CoralDark,
    MintLight, Mint, MintDark,
    SalmonLight, Salmon, SalmonDark,
    OliveLight, Olive, OliveDark,
    SkyBlueLight, SkyBlue, SkyBlueDark,
    AquaLight, Aqua, AquaDark,
    LavenderLight, Lavender, LavenderDark,
    RoseLight, Rose, RoseDark,
    MaroonLight, Maroon, MaroonDark,
    NavyLight, Navy, NavyDark,
    GoldLight, Gold, GoldDark,
    BronzeLight, Bronze, BronzeDark,
    SilverLight, Silver, SilverDark,
    ForestLight, Forest, ForestDark,
    SlateLight, Slate, SlateDark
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
                    if (LocalContentColor.current.isLight) Color.White else Color.Black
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