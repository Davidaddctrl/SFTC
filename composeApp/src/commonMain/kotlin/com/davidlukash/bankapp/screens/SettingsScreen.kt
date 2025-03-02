package com.davidlukash.bankapp.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.davidlukash.bankapp.Screen
import com.davidlukash.bankapp.database.Settings
import com.davidlukash.bankapp.dispatchIO
import com.davidlukash.bankapp.settingsDao
import java.util.*

class SettingsScreen : Screen("SettingsScreen") {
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
                        "Settings",
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center
                    )
                }
            }
        ) { innerPadding ->
            Column(modifier = Modifier.padding(innerPadding).padding(horizontal = 16.dp)) {
//                var country by remember { mutableStateOf(Locale.getDefault().country) }
//                DropdownSelection(
//                    "Country",
//                    countryMap,
//                    country
//                ) {
//                    country = it
//                    logger.info(country)
//                }
                val settings by remember { settingsDao.get() }.collectAsState(initial = Settings())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = settings.all_ip_addresses_visible,
                        onCheckedChange = {
                            dispatchIO {
                                settingsDao.update(
                                    settings.copy(all_ip_addresses_visible = it)
                                )
                            }
                        },
                    )
                    Text(text = "All IP Addresses Visible")
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = settings.dark_theme_enabled,
                        onCheckedChange = {
                            dispatchIO {
                                settingsDao.update(
                                    settings.copy(dark_theme_enabled = it)
                                )
                            }
                        },
                    )
                    Text(text = "Dark Theme")
                }
            }
        }
    }

    override fun initialize() {
    }

    override fun switchTo() {
    }
}