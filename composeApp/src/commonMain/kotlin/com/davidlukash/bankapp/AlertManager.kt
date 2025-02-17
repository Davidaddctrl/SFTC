package com.davidlukash.bankapp

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.window.DialogProperties

object AlertManager {
    private val openState = mutableStateOf(false)
    private var open by openState
    private var contentState: MutableState<@Composable AlertManager.() -> Unit> = mutableStateOf({})
    private var content by contentState

    fun show(content: @Composable AlertManager.() -> Unit) {
        this.content = content
        open = true
    }

    fun close() {
        open = false
    }

    fun openErrorDialog(exception: Exception) {
        openBasicMessageDialog(
            "Error",
            exception.message ?: "Error",
            hasDismiss = true,
            color = Color.Red,
            canDismiss = false
        )
    }

    fun openBasicMessageDialog(title: String, text: String, hasDismiss: Boolean, canDismiss: Boolean = true, color: Color = Color.Black, onDismiss: () -> Unit = {}) {
        show {
            AlertDialog(
                onDismissRequest = {
                    close()
                    onDismiss()
                },
                properties = DialogProperties(
                    dismissOnBackPress = canDismiss,
                    dismissOnClickOutside = canDismiss
                ),
                confirmButton = {},
                title = { Text(text = title) },
                text = { Text(text = text, color = color) },
                dismissButton = {
                    if (hasDismiss) {
                        TextButton(
                            onClick = {
                                close()
                                onDismiss()
                            }
                        ) {
                            Text(text = "Dismiss")
                        }
                    }
                }
            )
        }
    }

    @Composable
    operator fun invoke() {
        var open by remember { openState }
        var content by remember { contentState }
        if (open) {
            content()
        }
    }
}