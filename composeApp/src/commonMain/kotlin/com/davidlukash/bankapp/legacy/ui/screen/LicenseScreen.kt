package com.davidlukash.bankapp.legacy.ui.screen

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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.legacy.ui.manager.AlertManager
import com.davidlukash.bankapp.legacy.viewmodel.LicenseScreenViewModel


object LicenseScreen : Screen("LicenseScreen") {
    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    override fun MainContent() {
        val viewModel: LicenseScreenViewModel = viewModel { LicenseScreenViewModel() }
        val licenses by remember { viewModel.licensesMap }.collectAsState()

        LaunchedEffect(Unit) {
            viewModel.fetchLicenses()
        }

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
                                    onDismissRequest = { LocalAlertManager.close() },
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
                                                    TextButton(onClick = { LocalAlertManager.close() }) {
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
}