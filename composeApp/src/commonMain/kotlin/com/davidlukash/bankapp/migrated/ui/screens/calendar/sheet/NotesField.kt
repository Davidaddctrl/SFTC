package com.davidlukash.bankapp.migrated.ui.screens.calendar.sheet

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun NotesField(
    notes: String,
    focusRequester: FocusRequester = remember { FocusRequester() },
    setNotes: (String) -> Unit,
    onNext: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(
        targetValue = if (isFocused) 180f else 0f,
        animationSpec = tween(durationMillis = 500)
    )
    BasicTextField(
        value = notes,
        onValueChange = { setNotes(it) },
        textStyle = MaterialTheme.typography.bodyLarge.copy(
            color = LocalContentColor.current
        ),
        modifier = Modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, shape = RoundedCornerShape(16.dp))
            .padding(8.dp)
            .widthIn(min = BottomSheetDefaults.SheetMaxWidth / 3)
            .focusRequester(focusRequester)
            .onFocusChanged { focusState ->
                isFocused = focusState.isFocused
            }
            .animateContentSize(animationSpec = tween(durationMillis = 500))
            .then(
                if (isFocused)
                    Modifier
                        .height(MaterialTheme.typography.headlineLarge.fontSize.value.dp * 3 - 16.dp)
                else Modifier
            ),
        cursorBrush = SolidColor(LocalContentColor.current),
        decorationBox = { innerTextField ->
            Column {
                Row(horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Notes", style = LocalTextStyle.current.copy(fontWeight = FontWeight.Medium))
                    Icon(Icons.Filled.ArrowDropDown, null, Modifier.rotate(rotation))
                }
                if (isFocused)
                    innerTextField()
            }
        },
        keyboardActions = KeyboardActions(onNext = { onNext() })
    )
}