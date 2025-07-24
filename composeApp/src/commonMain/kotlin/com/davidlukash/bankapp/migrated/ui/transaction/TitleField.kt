package com.davidlukash.bankapp.migrated.ui.transaction

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun TitleField(
    description: String, setDescription: (String) -> Unit,
    focusRequester: FocusRequester = remember { FocusRequester() },
    modifier: Modifier = Modifier,
    onNext: () -> Unit,
) {
    BasicTextField(
        description,
        onValueChange = { setDescription(it) },
        textStyle = MaterialTheme.typography.headlineLarge.copy(
            fontWeight = FontWeight.Medium,
            color = LocalContentColor.current
        ),
        modifier = modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, shape = RoundedCornerShape(16.dp))
            .padding(8.dp)
            .focusRequester(focusRequester),
        cursorBrush = SolidColor(LocalContentColor.current),
        singleLine = true,
        decorationBox = { innerTextField ->
            Column {
                Text("Title", style = LocalTextStyle.current.copy(fontWeight = FontWeight.Medium))
                Box {
                    if (description.isEmpty())
                        Text(
                            "Title", style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Medium,
                            ),
                            color = LocalContentColor.current.copy(alpha = 0.5f)
                        )
                    innerTextField()
                }
            }
        },
        keyboardActions = KeyboardActions(onNext = { onNext() })
    )
}