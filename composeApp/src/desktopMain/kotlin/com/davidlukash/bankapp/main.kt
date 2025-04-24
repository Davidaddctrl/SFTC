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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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

@OptIn(ExperimentalComposeUiApi::class, ExperimentalFoundationApi::class)
@Composable
actual fun JetpackWebChart(
    configuration: JsonObject,
    backgroundColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier,
) {
    var currentKey by remember { mutableStateOf(0) }
    key(currentKey) {
        var bitmap by remember { mutableStateOf<ImageBitmap?>(null) }
        var size: IntSize by remember { mutableStateOf(IntSize(1, 1)) }
        var panel = remember { JFXPanel() }
        var webView: WebView? by remember { mutableStateOf(null) }
        var image: BufferedImage? by remember { mutableStateOf(null) }
        var frame by remember { mutableStateOf(JFrame("Debugging Web View")) }
        var graphics by remember { mutableStateOf(image?.createGraphics()) }
        var isLoaded by remember { mutableStateOf(false) }
        val density = LocalDensity.current
        val coroutineScope = rememberCoroutineScope()
        var currentScreen by remember { currentScreenState }
        var animationTimer: AnimationTimer? by remember { mutableStateOf(null) }
        val screen = LocalScreen.current
        val contentColor = MaterialTheme.colorScheme.contentColorFor(backgroundColor)

        fun shutdown() {
            Platform.runLater {
                animationTimer?.stop()
                animationTimer = null
                panel.removeAll()
                frame.removeAll()
                frame.contentPane.removeAll()
                frame.dispose()
                graphics?.dispose()
                graphics = null
                image?.flush()
                image = null
                webView?.engine?.load("about:blank")
            }
        }

        LaunchedEffect(currentScreen) {
            if (currentScreen != screen) {
                shutdown()
            }
        }

        LaunchedEffect(Unit) {
            var lastSize: IntSize? = null
            animationTimer = object : AnimationTimer() {
                var lastUpdateTime = System.nanoTime()
                var accumulatedTimeOneSecond = 0L
                var accumulatedTimeFrameRate = 0L
                var errorCount = 0

                override fun handle(now: Long) {
                    val deltaTime = now - lastUpdateTime
                    lastUpdateTime = now

                    // Run once every second or at the desired interval
                    accumulatedTimeOneSecond += deltaTime
                    accumulatedTimeFrameRate += deltaTime

                    if (accumulatedTimeOneSecond >= 100_000_000L) {
                        // Do UI updates (check size)
                        if (size != lastSize) {
                            Platform.runLater {
                                panel.setSize(size.width, size.height)
                                frame.setSize(size.width, size.height)
                                image = BufferedImage(panel.width, panel.height, BufferedImage.TYPE_INT_ARGB)
                                graphics = image?.createGraphics()
                                graphics?.setPaintMode()
                            }
                            lastSize = size
                        }

                        // Reset accumulated time to handle the next second
                        accumulatedTimeOneSecond = 0
                    }

                    if (accumulatedTimeFrameRate >= 16_000_000L) {
                        Platform.runLater {
                            try {
                                panel.paint(graphics)
                                bitmap = image?.toComposeImageBitmap() // Assuming conversion
                            } catch (e: Exception) {
                                e.printStackTrace()
                                errorCount++
                                if (errorCount == 10) {
                                    shutdown()
                                    currentKey++
                                }
                            }
                        }
                        accumulatedTimeFrameRate = 0
                    }
                }
            }

            animationTimer?.start()
        }

        LaunchedEffect(Unit) {
            SwingUtilities.invokeLater {
                frame = JFrame("Debugging Webview")
                frame.defaultCloseOperation = JFrame.DO_NOTHING_ON_CLOSE
                frame.setSize(1, 1)
                frame.layout = BorderLayout()
                frame.add(panel, BorderLayout.CENTER)
                frame.isVisible = false
            }
            Platform.runLater {
                webView = WebView()

                webView?.let { webView ->
                    val content = buildHTMLChart(configuration, chartJsPath, backgroundColor, contentColor)
                    webView.engine.loadContent(content)
                    webView.style = "" +
                            "-fx-background-color: transparent; "
                    webView.zoom = density.density.toDouble()
                    panel.scene = Scene(webView)
                    panel.scene.fill = Color.TRANSPARENT
                    panel.border = null
                    panel.revalidate()
                    panel.repaint()
                    coroutineScope.launch {
                        delay(500)
                        isLoaded = true
                    }
                }
            }
        }

        LaunchedEffect(density.density) {
            Platform.runLater {
                webView?.zoom = density.density.toDouble()
            }
        }

        LaunchedEffect(backgroundColor, isDarkTheme, isLoaded) {
            delay(250)
            if (isLoaded) {
                val defaultsScript = """
                            contentColor = "${contentColor.toHex()}";
                            backgroundColor = "${backgroundColor.toHex()}";
                            Chart.defaults.color = contentColor; // Default text color
                            Chart.defaults.backgroundColor = backgroundColor; // Background color (for tooltips, etc.)
                            Chart.defaults.borderColor = contentColor + '33'; // Border color (subtle)
                            
                            // Plugin settings
                            Chart.defaults.plugins.legend.labels.color = contentColor; // Legend text color
                            Chart.defaults.plugins.tooltip.backgroundColor = contentColor; // Tooltip background
                            Chart.defaults.plugins.tooltip.titleColor = backgroundColor; // Tooltip title color
                            Chart.defaults.plugins.tooltip.bodyColor = backgroundColor; // Tooltip text color
                        """.trimIndent()

                val script = """
                ctx = document.getElementById('chart').getContext('2d');
                chart.destroy();
                chart = new Chart(ctx, JSON.parse("${escapeForJavaScript(Json.encodeToString(configuration))}"));
                """.trimIndent()

                val cssCode = """
                    style = document.createElement('style');
                    style.innerHTML = `
                            html, body {
                              margin: 0;
                              padding: 0;
                              width: 100%;
                              height: 100%;
                              background-color: ${backgroundColor.toHtmlColor()};
                            }
                            
                            #chart-container {
                              width: 100vw;  /* Full width */
                              height: 100vh; /* Full height */
                              background-color: ${backgroundColor.toHtmlColor()};
                            }
                            
                            canvas {
                              width: 100% !important;
                              height: 100% !important;
                            }
                    `;
                    document.head.appendChild(style);
                """.trimIndent()
                Platform.runLater {
                    webView?.engine?.executeScript(defaultsScript)
                    webView?.engine?.executeScript(script)
                    webView?.engine?.executeScript(cssCode)
                }
            }
        }

        if (isLoaded) {
            Column(
                modifier = modifier
            ) {
                bitmap?.let { bitmap ->
                    Image(
                        bitmap,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize()
                            .onSizeChanged { newSize ->
                                size = newSize
                            }
                            .onPointerEvent(PointerEventType.Move) { event ->
                                val offset = event.changes.first().position
                                SwingUtilities.invokeLater {
                                    val awtEvent = AwtMouseEvent(
                                        panel,
                                        AwtMouseEvent.MOUSE_MOVED,
                                        System.currentTimeMillis(),
                                        0,
                                        offset.x.toInt(),
                                        offset.y.toInt(),
                                        0,
                                        false
                                    )
                                    panel.dispatchEvent(awtEvent)
                                }
                            }
                            .onPointerEvent(PointerEventType.Scroll) { event ->
                                val offset = event.changes.first().position
                                val scrollAmount = event.changes.first().scrollDelta.y
                                SwingUtilities.invokeLater {

                                    val wheelRotation = if (scrollAmount < 0) -1 else 1

                                    val awtEvent = MouseWheelEvent(
                                        frame,
                                        MouseWheelEvent.MOUSE_WHEEL,
                                        System.currentTimeMillis(),
                                        0,
                                        offset.x.toInt(),
                                        offset.y.toInt(),
                                        0,
                                        false,
                                        MouseWheelEvent.WHEEL_UNIT_SCROLL,
                                        10,
                                        wheelRotation * 10
                                    )

                                    panel.dispatchEvent(awtEvent)
                                }
                            }
                            .onPointerEvent(PointerEventType.Enter) { event ->
                                val offset = event.changes.first().position
                                SwingUtilities.invokeLater {
                                    val awtEvent = AwtMouseEvent(
                                        panel,
                                        AwtMouseEvent.MOUSE_ENTERED,
                                        System.currentTimeMillis(),
                                        0,
                                        offset.x.toInt(),
                                        offset.y.toInt(),
                                        0,
                                        false
                                    )
                                    panel.dispatchEvent(awtEvent)
                                }
                            }
                            .onPointerEvent(PointerEventType.Exit) { event ->
                                val offset = event.changes.first().position
                                SwingUtilities.invokeLater {
                                    val awtEvent = AwtMouseEvent(
                                        panel,
                                        AwtMouseEvent.MOUSE_EXITED,
                                        System.currentTimeMillis(),
                                        0,
                                        offset.x.toInt(),
                                        offset.y.toInt(),
                                        0,
                                        false
                                    )
                                    panel.dispatchEvent(awtEvent)
                                }
                            }
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onPress = { offset ->
                                        Platform.runLater {
                                            val pressEvent = MouseEvent(
                                                MouseEvent.MOUSE_PRESSED,
                                                offset.x.toDouble(), offset.y.toDouble(),
                                                offset.x.toDouble(), offset.y.toDouble(),
                                                MouseButton.PRIMARY, 1,
                                                false, false, false, false,
                                                true, false, false, true,
                                                false, false, null
                                            )
                                            panel.scene.root.fireEvent(pressEvent)
                                        }
                                    },
                                    onTap = { offset ->
                                        Platform.runLater {
                                            val pressEvent = MouseEvent(
                                                MouseEvent.MOUSE_PRESSED,
                                                offset.x.toDouble(), offset.y.toDouble(),
                                                offset.x.toDouble(), offset.y.toDouble(),
                                                MouseButton.PRIMARY, 1,
                                                false, false, false, false,
                                                true, false, false, true,
                                                false, false, null
                                            )
                                            panel.scene.root.fireEvent(pressEvent)

                                            val releaseEvent = MouseEvent(
                                                MouseEvent.MOUSE_RELEASED,
                                                offset.x.toDouble(), offset.y.toDouble(),
                                                offset.x.toDouble(), offset.y.toDouble(),
                                                MouseButton.PRIMARY, 1,
                                                false, false, false, false,
                                                false, true, false, true,
                                                false, false, null
                                            )
                                            panel.scene.root.fireEvent(releaseEvent)

                                            val clickEvent = MouseEvent(
                                                MouseEvent.MOUSE_CLICKED,
                                                offset.x.toDouble(), offset.y.toDouble(),
                                                offset.x.toDouble(), offset.y.toDouble(),
                                                MouseButton.PRIMARY, 1,
                                                false, false, false, false,
                                                false, false, false, true,
                                                false, false, null
                                            )
                                            panel.scene.root.fireEvent(clickEvent)
                                        }
                                    },
                                    onDoubleTap = { offset ->
                                        Platform.runLater {
                                            val pressEvent = MouseEvent(
                                                MouseEvent.MOUSE_PRESSED,
                                                offset.x.toDouble(), offset.y.toDouble(),
                                                offset.x.toDouble(), offset.y.toDouble(),
                                                MouseButton.PRIMARY, 2,
                                                false, false, false, false,
                                                true, false, false, true,
                                                false, false, null
                                            )
                                            panel.scene.root.fireEvent(pressEvent)

                                            val releaseEvent = MouseEvent(
                                                MouseEvent.MOUSE_RELEASED,
                                                offset.x.toDouble(), offset.y.toDouble(),
                                                offset.x.toDouble(), offset.y.toDouble(),
                                                MouseButton.PRIMARY, 2,
                                                false, false, false, false,
                                                false, true, false, true,
                                                false, false, null
                                            )
                                            panel.scene.root.fireEvent(releaseEvent)

                                            val clickEvent = MouseEvent(
                                                MouseEvent.MOUSE_CLICKED,
                                                offset.x.toDouble(), offset.y.toDouble(),
                                                offset.x.toDouble(), offset.y.toDouble(),
                                                MouseButton.PRIMARY, 2,
                                                false, false, false, false,
                                                false, false, false, true,
                                                false, false, null
                                            )
                                            panel.scene.root.fireEvent(clickEvent)
                                        }
                                    },
                                    onLongPress = { offset ->
                                        Platform.runLater {
                                            val pressEvent = MouseEvent(
                                                MouseEvent.MOUSE_PRESSED,
                                                offset.x.toDouble(), offset.y.toDouble(),
                                                offset.x.toDouble(), offset.y.toDouble(),
                                                MouseButton.PRIMARY, 1,
                                                false, false, false, false,
                                                true, false, false, true,
                                                false, false, null
                                            )
                                            panel.scene.root.fireEvent(pressEvent)
                                        }
                                    }
                                )
                            }
                    )
                }
            }
        } else {
            Column(
                modifier = modifier,
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(16.dp))
                Text("Loading Chart...")
            }
        }
    }
}