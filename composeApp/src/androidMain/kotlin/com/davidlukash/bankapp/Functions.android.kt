package com.davidlukash.bankapp

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.viewinterop.AndroidView
import com.davidlukash.bankapp.migrated.database.Database
import com.davidlukash.bankapp.legacy.License
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

actual fun getDatabase(): Database {
    return MainActivity.db!!
}

actual fun getLicense(type: License): String =

    try {
        MainActivity.assets!!.open(type.name.toList().joinToString(separator = "") { it.lowercase() } + ".txt").reader()
            .use { it.readText() }
    } catch (e: Exception) {
        e.printStackTrace()
        "License not found"
    }


@SuppressLint("SetJavaScriptEnabled")
@Composable
actual fun JetpackWebChart(configuration: JsonObject, backgroundColor: Color, modifier: Modifier) {
    var webView: WebView? by remember { mutableStateOf(null) }
    var key by remember { mutableStateOf(0) }
    val contentColor = MaterialTheme.colorScheme.contentColorFor(backgroundColor)
//    val configuration = remember(configuration) {
//        JsonObject(configuration.toMutableMap().apply {
//            this["backgroundColor"] = JsonPrimitive(backgroundColor.toHtmlColor())
//        })
//    }
    AndroidView(
        factory = { context ->
            val thisWebView = WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.MATCH_PARENT
                )
                settings.javaScriptEnabled = true
                // Use loadDataWithBaseURL to correctly include the JS file
                settings.allowFileAccess = true
                settings.allowContentAccess = true
                settings.domStorageEnabled = true
                settings.javaScriptCanOpenWindowsAutomatically = true


                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
                        view.loadUrl(url)
                        return true
                    }

                    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                        val url = request?.url.toString()
                        view?.loadUrl(url)
                        return true
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        val defaultsScript = """
                            var contentColor = "${contentColor.toHex()}";
                            var backgroundColor = "${backgroundColor.toHex()}";
                            Chart.defaults.color = contentColor; // Default text color
                            Chart.defaults.backgroundColor = backgroundColor; // Background color (for tooltips, etc.)
                            Chart.defaults.borderColor = contentColor + '33'; // Border color (subtle)
                            
                            // Plugin settings
                            Chart.defaults.plugins.legend.labels.color = contentColor; // Legend text color
                            Chart.defaults.plugins.tooltip.backgroundColor = contentColor; // Tooltip background
                            Chart.defaults.plugins.tooltip.titleColor = backgroundColor; // Tooltip title color
                            Chart.defaults.plugins.tooltip.bodyColor = backgroundColor; // Tooltip text color

                            // Axis settings
                            Chart.defaults.scales.x.ticks.color = contentColor; // X-axis text color
                            Chart.defaults.scales.y.ticks.color = contentColor; // Y-axis text color
                            Chart.defaults.scales.x.grid.color = contentColor + '33'; // Subtle X gridlines
                            Chart.defaults.scales.y.grid.color = contentColor + '33'; // Subtle Y gridlines

                        """.trimIndent()

                        val script = """
                var ctx = document.getElementById('chart').getContext('2d');
                var chart = new Chart(ctx, JSON.parse("${escapeForJavaScript(Json.encodeToString(configuration))}"));
                """.trimIndent()

                        val cssCode = """
                    var style = document.createElement('style');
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

                        webView?.evaluateJavascript(defaultsScript) {
                            webView?.evaluateJavascript(script) {
                                webView?.evaluateJavascript(cssCode) { }
                            }
                        }

                        key++
                    }
                }

                loadUrl("http://127.0.0.1:8080/chart.html")
            }
            webView = thisWebView
            thisWebView
        },
        modifier = modifier
    )

    LaunchedEffect(backgroundColor, contentColor, isDarkTheme, key) {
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

        webView?.evaluateJavascript(defaultsScript) {
            webView?.evaluateJavascript(script) {
                webView?.evaluateJavascript(cssCode) { }
            }
        }
    }
}