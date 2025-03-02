package com.davidlukash.bankapp.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.zIndex
import com.davidlukash.bankapp.License
import com.davidlukash.bankapp.Screen
import com.davidlukash.bankapp.getLicense


class LicenseScreen : Screen("LicenseScreen") {
    val licenses: MutableMap<String, String> = mutableMapOf()
    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    override fun buildUI() {
        Scaffold(
            topBar = {
                Column(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top
                ) {
                    Text(
                        "Licenses",
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center
                    )
                }
            }
        ) { innerPadding ->
            LazyVerticalGrid(
                modifier = Modifier
                    .padding(16.dp)
                    .padding(innerPadding)
                    .fillMaxSize(),
                columns = GridCells.Adaptive(154.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(licenses.keys.toList()) { license ->
                    val text = licenses[license]
                    Button(
                        onClick = {
                            LocalAlertManager.show {
                                Popup(
                                    onDismissRequest = { close() },
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(MaterialTheme.colorScheme.background)
                                            .padding(16.dp)
                                    ) {
                                        Scaffold(
                                            topBar = {
                                                Row(modifier = Modifier.fillMaxWidth()
                                                        .background(MaterialTheme.colorScheme.background)
                                                        .zIndex(999f)) {
                                                    Text(
                                                        text = "License for $license",
                                                        style = MaterialTheme.typography.headlineMedium,
                                                    )
                                                }
                                            },
                                            bottomBar = {
                                                Row(horizontalArrangement = Arrangement.End,
                                                    modifier = Modifier.fillMaxWidth()
                                                        .background(MaterialTheme.colorScheme.background)
                                                        .zIndex(999f)) {
                                                    Button(onClick = { close() }) {
                                                        Text("Dismiss")
                                                    }
                                                }
                                            }
                                        ) { innerPadding ->
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .verticalScroll(rememberScrollState())
                                                    .padding(innerPadding)
                                                    .padding(16.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                SelectionContainer {
                                                    Text(
                                                        text = text ?: "License not found",
                                                        style = MaterialTheme.typography.bodyMedium.copy(
                                                            fontFamily = FontFamily.Monospace
                                                        )
                                                    )
                                                }
                                            }
                                        }

                                    }
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp), // Adjust corner radius as needed
                        modifier = Modifier.size(128.dp)
                    ) {
                        Text(license, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }

    override fun initialize() {
        licenses["Kotlinx Datetime"] = getLicense(License.KOTLIN_X_DATETIME_LICENSE)
        licenses["Kotlinx Coroutines"] = getLicense(License.KOTLIN_X_COROUTINE_LICENSE)
        licenses["Compose Multiplatform"] = getLicense(License.COMPOSE_MULTIPLATFORM_LICENSE)
        licenses["Android Jetpack"] = getLicense(License.ANDROID_X_LICENSE)
        licenses["Ktor"] = getLicense(License.KTOR_LICENSE)
        licenses["SLF4J"] = getLicense(License.SL4J_LICENSE)
    }

    override fun switchTo() {
    }

}