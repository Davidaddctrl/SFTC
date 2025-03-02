package com.davidlukash.bankapp

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.window.DialogProperties

open class AlertManager {
    private val openState = mutableStateOf(false)
    private var open by openState
    private var contentState: MutableState<@Composable AlertManager.() -> Unit> = mutableStateOf({})
    private var content by contentState

    fun show(content: @Composable AlertManager.() -> Unit) {
        this.content = {
            content.invoke(this)
        }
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

    fun openConfirmDismissDialog(
        title: String,
        text: String,
        dismissText: String = "Dismiss",
        confirmButton: @Composable AlertManager.() -> Unit,
    ) {
        show {
            AlertDialog(
                onDismissRequest = {
                    close()
                },
                properties = DialogProperties(
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true
                ),
                confirmButton = {
                    confirmButton.invoke(this)
                },
                title = { Text(text = title) },
                text = { Text(text = text) },
                dismissButton = {
                    TextButton(
                        onClick = {
                            close()
                        }
                    ) {
                        Text(text = dismissText)
                    }
                }
            )
        }
    }

    fun openBasicMessageDialog(
        title: String,
        text: String,
        hasDismiss: Boolean,
        canDismiss: Boolean = true,
        color: Color = Color.White,
        onDismiss: () -> Unit = {},
    ) {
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
    fun Display() {
        var open by remember { openState }
        var content by remember { contentState }
        if (open) content()
    }

    companion object : AlertManager()
}