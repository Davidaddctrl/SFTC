package com.davidlukash.bankapp.migrated.ui.screens.homescreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.ui.input.ColorPickerField
import com.davidlukash.bankapp.migrated.ui.input.predefinedColors
import com.davidlukash.bankapp.migrated.viewmodels.HomeScreenViewModel
import kotlinx.coroutines.launch
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAccountSheet(scaffoldState: BottomSheetScaffoldState) {
    val viewModel: HomeScreenViewModel = viewModel(factory = ViewModelFactory)
    val accounts by remember { viewModel.accounts }.collectAsState()
    val accountNames by derivedStateOf {
        accounts.map {
            it.second.name
        }
    }
    var accountName by remember { mutableStateOf("") }
    var canCreate by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    var color by remember { mutableStateOf(predefinedColors[Random.nextInt(0, predefinedColors.size)]) }
    val colorPickerRequester = remember { FocusRequester() }

    Scaffold(
        modifier = Modifier.fillMaxSize().background(color = MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(16.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        topBar = {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Create Account", style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        },
        bottomBar = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp, alignment = Alignment.End),
                modifier = Modifier.fillMaxWidth()
            ) {
                TextButton(onClick = { coroutineScope.launch { scaffoldState.bottomSheetState.hide() } }) {
                    Text("Dismiss")
                }
                Button(
                    onClick = {
                        coroutineScope.launch { scaffoldState.bottomSheetState.hide() }
                        viewModel.addAccount(accountName, color)
                    },
                    enabled = canCreate
                ) {
                    Text("Create")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding).fillMaxWidth().padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TextField(
                label = { Text("Account Name") },
                value = accountName,
                onValueChange = {
                    accountName = it
                    canCreate =
                        accountName == accountName.removePrefix(" ").removeSuffix(" ")
                                && accountName.isNotBlank()
                                && !accountNames.contains(accountName)
                },
                singleLine = true,
                keyboardActions = KeyboardActions(onDone = {
                    if (canCreate) {
                        colorPickerRequester.requestFocus()
                    }
                }),
            )
            ColorPickerField(color, colorPickerRequester) { color = it }
        }
    }
}