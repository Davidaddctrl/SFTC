package com.davidlukash.bankapp

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.davidlukash.bankapp.legacy.ui.App
import com.davidlukash.bankapp.legacy.ui.LocalScreen
import com.davidlukash.bankapp.legacy.ui.currentScreenState
import com.davidlukash.bankapp.legacy.init
import javafx.animation.AnimationTimer
import javafx.application.Platform
import javafx.embed.swing.JFXPanel
import javafx.scene.Scene
import javafx.scene.input.MouseButton
import javafx.scene.input.MouseEvent
import javafx.scene.paint.Color
import javafx.scene.web.WebView
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import java.awt.BorderLayout
import java.awt.event.MouseWheelEvent
import java.awt.image.BufferedImage
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import javax.swing.JFrame
import javax.swing.SwingUtilities
import java.awt.event.MouseEvent as AwtMouseEvent

val chartJsPath: File? by lazy {
    // Load chart.js from resources
    val resourceStream: InputStream? = object {}.javaClass.getResourceAsStream("/chart.js")

    if (resourceStream != null) {
        // Create a temporary file
        val tempFile = File.createTempFile("chart", ".js")

        tempFile.deleteOnExit()

        // Copy resource contents to temp file
        resourceStream.use { input ->
            FileOutputStream(tempFile).use { output ->
                input.copyTo(output)
            }
        }

        return@lazy tempFile
    } else {
        return@lazy null
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3WindowSizeClassApi::class)
fun main() {
    System.setProperty("prism.order", "d3d")
    System.setProperty("prism.allowhidpi", "false")
    Platform.startup {}
    Platform.setImplicitExit(false)
    init()


    application {
        val state = rememberWindowState(width = 1600.dp, height = 900.dp)
        Window(
            onCloseRequest = ::exitApplication,
            title = "Simple Finance - Take Control",
            state = state
        ) {
            MaterialTheme(
                colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
            ) {
                com.davidlukash.bankapp.migrated.ui.App(WindowSizeClass.calculateFromSize(state.size))
            }
        }
    }
}