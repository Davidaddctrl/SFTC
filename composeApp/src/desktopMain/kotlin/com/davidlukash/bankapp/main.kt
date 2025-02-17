package com.davidlukash.bankapp

import androidx.compose.foundation.layout.size
import androidx.compose.material.Icon
import androidx.compose.material.IconToggleButton
import androidx.compose.material.TextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import bankappcompose.composeapp.generated.resources.Res
import bankappcompose.composeapp.generated.resources.edit
import bankappcompose.composeapp.generated.resources.edit_off
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.jetbrains.compose.resources.painterResource

var state: WindowState? = null



fun main() {
    init()
    application {
        state = rememberWindowState(width = 1600.dp, height = 900.dp)
        Window(
            onCloseRequest = ::exitApplication,
            title = "BankAppCompose",
            state = state!!
        ) {
            App()
        }
    }
}


//@OptIn(DelicateCoroutinesApi::class)
//fun main() = application {
//    Window(
//        onCloseRequest = ::exitApplication,
//    ) {
//        var text by remember { mutableStateOf("0.00") }
//        var lastValidValue by remember { mutableStateOf(text) }
//        var rawValidValue by remember { mutableStateOf(text) }
//        var editing by remember { mutableStateOf(false) }
//        fun onSubmit(value: Double) {
//            println("Value: $value")
//        }
//        TextField(
//            value = text,
//            onValueChange = { newValue ->
//                text = newValue.filter { it.isDigit() or (it == '.') }
//                try {
//                    lastValidValue = formatMoney(text.toDouble()).replace("£", "")
//                    rawValidValue = lastValidValue.replace(",", "")
//                    onSubmit(
//                        rawValidValue.toDouble()
//                    )
//                } catch (_: Exception) {
//
//                }
//            },
//            enabled = editing,
//            trailingIcon = {
//                IconToggleButton(
//                    checked = editing,
//                    onCheckedChange = {
//                        editing = it
//                        if (editing) {
//                            text = rawValidValue.toString()
//                        } else {
//                            text = lastValidValue.toString()
//                        }
//                                      },
//                ) {
//                    Icon(
//                        painter = if (editing) painterResource(Res.drawable.edit_off) else painterResource(Res.drawable.edit),
//                        contentDescription = "Edit",
//                        tint = Color.Black,
//                        modifier = Modifier.size(24.dp)
//                    )
//                }
//            }
//        )
//    }
//}