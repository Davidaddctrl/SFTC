package com.davidlukash.bankapp.migrated.ui.input

import androidx.compose.foundation.clickable
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DropdownSelection(
    label: String,
    options: List<String>,
    startingOption: String,
    modifier: Modifier = Modifier,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var selectedOption by remember { mutableStateOf(startingOption) }
    LaunchedEffect(options) {
        selectedOption = startingOption
    }
    val focusRequester = remember { FocusRequester() } // Initialize FocusRequester

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        TextField(
            value = selectedOption,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryEditable)
                .focusRequester(focusRequester) // Apply the FocusRequester
                .clickable {
                    focusRequester.requestFocus()
                    expanded = true
                }.then(modifier) // Ensure focus is requested
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    onClick = {
                        selectedOption = option
                        expanded = false
                        onOptionSelected(option)
                    },
                    text = { Text(option) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> DropdownSelection(
    label: String,
    options: Map<String, T>,
    startingOption: T,
    modifier: Modifier = Modifier,
    onOptionSelected: (T) -> Unit
) {
    val reverseOptions = options.entries.associate { (key, value) -> value to key }
    DropdownSelection(label, options.keys.toList(), reverseOptions[startingOption]!!, modifier) { optionText ->
        onOptionSelected.invoke(
            options[optionText]!!
        )
    }
}

