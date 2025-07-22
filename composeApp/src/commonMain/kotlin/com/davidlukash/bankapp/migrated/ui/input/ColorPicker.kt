package com.davidlukash.bankapp.migrated.ui.input

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import bankappcompose.composeapp.generated.resources.Res
import bankappcompose.composeapp.generated.resources.palette
import com.davidlukash.bankapp.isLight
import org.jetbrains.compose.resources.vectorResource


@Composable
fun getSpecificRed() = if (LocalContentColor.current.isLight) Color(0xFFE57373) else Color(220, 20, 60)

@Composable
fun getSpecificGreen() = if (LocalContentColor.current.isLight) Color(0xFF81C784) else Color(0xFF388E3C)

val colorPairs = listOf(
    Pair("Brown", Color(165, 42, 42)),
    Pair("Dark Gray", Color(169, 169, 169)),
    Pair("Dark Red", Color(139, 0, 0)),
    Pair("Dim Gray", Color(105, 105, 105)),
    Pair("Firebrick", Color(178, 34, 34)),
    Pair("Gainsboro", Color(220, 220, 220)),
    Pair("Gray", Color(128, 128, 128)),
    Pair("Indian Red", Color(205, 92, 92)),
    Pair("Light Coral", Color(240, 128, 128)),
    Pair("Light Gray", Color(211, 211, 211)),
    Pair("Maroon", Color(128, 0, 0)),
    Pair("Red", Color(255, 0, 0)),
    Pair("Rosy Brown", Color(188, 143, 143)),
    Pair("Silver", Color(192, 192, 192)),
    Pair("Salmon", Color(250, 128, 114)),
    Pair("Tomato", Color(255, 99, 71)),
    Pair("Dark Salmon", Color(233, 150, 122)),
    Pair("Coral", Color(255, 127, 80)),
    Pair("Orange Red", Color(255, 69, 0)),
    Pair("Light Salmon", Color(255, 160, 122)),
    Pair("Sienna", Color(160, 82, 45)),
    Pair("Chocolate", Color(210, 105, 30)),
    Pair("Saddle Brown", Color(139, 69, 19)),
    Pair("Sandy Brown", Color(244, 164, 96)),
    Pair("Peach Puff", Color(255, 218, 185)),
    Pair("Peru", Color(205, 133, 63)),
    Pair("Dark Orange", Color(255, 140, 0)),
    Pair("Burly Wood", Color(222, 184, 135)),
    Pair("Antique White", Color(250, 235, 215)),
    Pair("Tan", Color(210, 180, 140)),
    Pair("Navajo White", Color(255, 222, 173)),
    Pair("Blanched Almond", Color(255, 235, 205)),
    Pair("Papaya Whip", Color(255, 239, 213)),
    Pair("Moccasin", Color(255, 228, 181)),
    Pair("Orange", Color(255, 165, 0)),
    Pair("Wheat", Color(245, 222, 179)),
    Pair("Dark Goldenrod", Color(184, 134, 11)),
    Pair("Goldenrod", Color(218, 165, 32)),
    Pair("Corn Silk", Color(255, 248, 220)),
    Pair("Gold", Color(255, 215, 0)),
    Pair("Lemon Chiffon", Color(255, 250, 205)),
    Pair("Khaki", Color(240, 230, 140)),
    Pair("Pale Goldenrod", Color(238, 232, 170)),
    Pair("Dark Khaki", Color(189, 183, 107)),
    Pair("Yellow", Color(255, 255, 0)),
    Pair("Olive Drab", Color(107, 142, 35)),
    Pair("Yellow Green", Color(154, 205, 50)),
    Pair("Dark Olive Green", Color(85, 107, 47)),
    Pair("Green Yellow", Color(173, 255, 47)),
    Pair("Chartreuse", Color(127, 255, 0)),
    Pair("Lawn Green", Color(124, 252, 0)),
    Pair("Dark Green", Color(0, 100, 0)),
    Pair("Dark Sea Green", Color(143, 188, 143)),
    Pair("Forest Green", Color(34, 139, 34)),
    Pair("Green", Color(0, 128, 0)),
    Pair("Light Green", Color(144, 238, 144)),
    Pair("Lime", Color(0, 255, 0)),
    Pair("Lime Green", Color(50, 205, 50)),
    Pair("Pale Green", Color(152, 251, 152)),
    Pair("Sea Green", Color(46, 139, 87)),
    Pair("Medium Sea Green", Color(60, 179, 113)),
    Pair("Spring Green", Color(0, 255, 127)),
    Pair("Medium Spring Green", Color(0, 250, 154)),
    Pair("Medium Aquamarine", Color(102, 205, 170)),
    Pair("Aquamarine", Color(127, 255, 212)),
    Pair("Turquoise", Color(64, 224, 208)),
    Pair("Light Sea Green", Color(32, 178, 170)),
    Pair("Medium Turquoise", Color(72, 209, 204)),
    Pair("Cyan", Color(0, 255, 255)),
    Pair("Dark Cyan", Color(0, 139, 139)),
    Pair("Dark Slate Gray", Color(47, 79, 79)),
    Pair("Pale Turquoise", Color(175, 238, 238)),
    Pair("Teal", Color(0, 128, 128)),
    Pair("Dark Turquoise", Color(0, 206, 209)),
    Pair("Cadet Blue", Color(95, 158, 160)),
    Pair("Powder Blue", Color(176, 224, 230)),
    Pair("Light Blue", Color(173, 216, 230)),
    Pair("Deep Sky Blue", Color(0, 191, 255)),
    Pair("Sky Blue", Color(135, 206, 235)),
    Pair("Light Sky Blue", Color(135, 206, 250)),
    Pair("Steel Blue", Color(70, 130, 180)),
    Pair("Dodger Blue", Color(30, 144, 255)),
    Pair("Light Slate Gray", Color(119, 136, 153)),
    Pair("Slate Gray", Color(112, 128, 144)),
    Pair("Light Steel Blue", Color(176, 196, 222)),
    Pair("Cornflower Blue", Color(100, 149, 237)),
    Pair("Royal Blue", Color(65, 105, 225)),
    Pair("Blue", Color(0, 0, 255)),
    Pair("Dark Blue", Color(0, 0, 139)),
    Pair("Medium Blue", Color(0, 0, 205)),
    Pair("Midnight Blue", Color(25, 25, 112)),
    Pair("Navy", Color(0, 0, 128)),
    Pair("Slate Blue", Color(106, 90, 205)),
    Pair("Dark Slate Blue", Color(72, 61, 139)),
    Pair("Medium Slate Blue", Color(123, 104, 238)),
    Pair("Medium Purple", Color(147, 112, 219)),
    Pair("Blue Violet", Color(138, 43, 226)),
    Pair("Indigo", Color(75, 0, 130)),
    Pair("Dark Orchid", Color(153, 50, 204)),
    Pair("Dark Violet", Color(148, 0, 211)),
    Pair("Medium Orchid", Color(186, 85, 211)),
    Pair("Dark Magenta", Color(139, 0, 139)),
    Pair("Magenta", Color(255, 0, 255)),
    Pair("Plum", Color(221, 160, 221)),
    Pair("Purple", Color(128, 0, 128)),
    Pair("Thistle", Color(216, 191, 216)),
    Pair("Violet", Color(238, 130, 238)),
    Pair("Orchid", Color(218, 112, 214)),
    Pair("Medium Violet Red", Color(199, 21, 133)),
    Pair("Deep Pink", Color(255, 20, 147)),
    Pair("Hot Pink", Color(255, 105, 180)),
    Pair("Pale Violet Red", Color(219, 112, 147)),
    Pair("Crimson", Color(220, 20, 60)),
    Pair("Pink", Color(255, 192, 203)),
    Pair("Light Pink", Color(255, 182, 193))
)

val predefinedColors = colorPairs.map { it.second }

val predefinedColorNames = colorPairs.map { it.first }

val colorMap = predefinedColors.zip(predefinedColorNames).toMap()

@Composable
fun ColorSurface(selectedColor: Color, color: Color, size: Dp = 36.dp, onColorSelected: (Color) -> Unit) {
    Box(modifier = Modifier.padding(2.dp)) {
        Surface(
            modifier = Modifier
                .size(size)
                .clickable { onColorSelected(color) }
                .aspectRatio(1f),
            color = color,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(
                if (color == selectedColor) 2.dp else 1.dp, if (color == selectedColor)
                    if (LocalContentColor.current.isLight) Color.White else Color.Black
                else
                    DividerDefaults.color
            )
        ) {}
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColorPickerPopup(initialColor: Color, closePopup: () -> Unit, setColor: (Color) -> Unit) {
    BasicAlertDialog(
        onDismissRequest = { closePopup() },
    ) {
        AdvancedColorPicker(initialColor, closePopup, setColor, modifier = Modifier.width(512.dp))
    }
}

@Composable
fun SimpleColorPicker(selectedColor: Color, onColorSelected: (Color) -> Unit) {
    val colors = predefinedColors

    LazyVerticalGrid(
        columns = GridCells.Adaptive(36.dp),
        modifier = Modifier.padding(16.dp),
    ) {
        items(colors.size) { index ->
            val color = colors[index]
            ColorSurface(selectedColor = selectedColor, color = color, onColorSelected = onColorSelected)
        }
    }
}

@Composable
fun AdvancedColorPicker(
    initialColor: Color,
    close: () -> Unit,
    setColor: (Color) -> Unit,
    modifier: Modifier = Modifier,
    surfaceColor: Color = MaterialTheme.colorScheme.surface,
) {
    var pendingColor by remember { mutableStateOf(initialColor) }
    val colorText by derivedStateOf { colorMap[pendingColor] ?: "Unknown" }
    val contentColor = if (pendingColor.isLight) Color.Black else Color.White
    Surface(
        color = surfaceColor,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 8.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().background(pendingColor, shape = CircleShape)
                    .padding(horizontal = 16.dp).height(60.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Select Color",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = contentColor,
                )
                Icon(
                    imageVector = vectorResource(Res.drawable.palette),
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(48.dp)
                )
            }
            SimpleColorPicker(pendingColor) {
                pendingColor = it
            }
            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth().background(pendingColor, shape = CircleShape)
                    .padding(horizontal = 16.dp).height(60.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    colorText, color = contentColor, style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Medium
                    )
                )
                Spacer(modifier = Modifier.weight(1f))
                TextButton(
                    onClick = {
                        close()
                    }
                ) {
                    Text("Dismiss", color = contentColor)
                }
                Button(
                    onClick = {
                        close()
                        setColor(pendingColor)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = contentColor,
                    )
                ) {
                    Text("Select", color = pendingColor)
                }
            }
        }
    }
}

@Composable
fun ColorPickerField(
    color: Color,
    buttonFocusRequester: FocusRequester = remember { FocusRequester() },
    label: @Composable () -> Unit = {},
    setColor: (Color) -> Unit,
) {
    var value by remember { mutableStateOf(colorMap[color] ?: "Unknown") }
    var colorPickerOpened by remember { mutableStateOf(false) }
    val contentColor = if (color.isLight) Color.Black else Color.White
    val textFieldColors = TextFieldDefaults.colors()

    TextField(
        value = value,
        onValueChange = { text ->
            val mappedNames = predefinedColorNames.map { it.lowercase() }
            val mappedValue = text.lowercase()
            val filtered = mappedNames.filter { name ->
                name.startsWith(mappedValue) || mappedValue.startsWith(name)
            }.sorted()
            val matchValue = filtered.getOrElse(0) { mappedNames[0] }
            val matchIndex = mappedNames.lastIndexOf(matchValue)
            val match = predefinedColorNames[matchIndex]
            if ( matchValue.startsWith(mappedValue) || mappedValue.startsWith(matchValue) ) {
                value = match.take(text.length)
            }
        },
        singleLine = true,
        label = {
            Row {
                Surface(
                    modifier = Modifier.width(210.dp).height(20.dp),
                    color = color,
                    shape = CircleShape
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 6.dp).fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        CompositionLocalProvider(
                            LocalContentColor provides contentColor,
                        ) {
                            label()
                        }
                    }
                }
            }
        },
        trailingIcon = {
            IconButton(
                onClick = { colorPickerOpened = true },
                modifier = Modifier.focusable().focusRequester(buttonFocusRequester)
            ) {
                Icon(
                    imageVector = vectorResource(Res.drawable.palette),
                    contentDescription = null,
                    modifier = Modifier
                        .size(32.dp)
                )
            }
        },
        modifier = Modifier.focusable(),
        visualTransformation = object : VisualTransformation {
            override fun filter(text: AnnotatedString): TransformedText {
                val mappedNames = predefinedColorNames.map { it.lowercase() }
                val mappedValue = text.text.lowercase()
                val filtered = mappedNames.filter { name ->
                    name.startsWith(mappedValue) || mappedValue.startsWith(name)
                }.sorted()
                val matchValue = filtered.getOrElse(0) { mappedNames[0] }
                val matchIndex = mappedNames.lastIndexOf(matchValue)
                val match = predefinedColorNames[matchIndex]
                val afterLength = match.length - mappedValue.length
                var after = match.reversed().take(
                    if (afterLength <= -1) match.length else afterLength
                ).reversed()
                if ( !(matchValue.startsWith(mappedValue) || mappedValue.startsWith(matchValue)) ) {
                    after = ""
                }
                val color = predefinedColors[matchIndex]
                setColor(color)
                val transformedText = buildAnnotatedString {
                    append(text)
                    withStyle(SpanStyle(background = textFieldColors.textSelectionColors.backgroundColor)) {
                        append(after)
                    }
                }
                return TransformedText(
                    transformedText,
                    object : OffsetMapping {
                        override fun originalToTransformed(offset: Int): Int {
                            return minOf(offset, text.length)
                        }

                        override fun transformedToOriginal(offset: Int): Int {
                            return minOf(offset, text.length)
                        }

                    }
                )
            }

        }
    )

    if (colorPickerOpened) {
        ColorPickerPopup(
            color,
            closePopup = { colorPickerOpened = false },
            setColor = {
                value = predefinedColorNames[predefinedColors.indexOf(it)]
                setColor(it)
            }
        )
    }
}