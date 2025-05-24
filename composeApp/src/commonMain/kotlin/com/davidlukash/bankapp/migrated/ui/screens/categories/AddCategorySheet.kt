package com.davidlukash.bankapp.migrated.ui.screens.categories

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.BottomSheetScaffoldState
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.database.entities.Category
import com.davidlukash.bankapp.migrated.ui.BottomSheetLayout
import com.davidlukash.bankapp.migrated.ui.input.ColorPickerField
import com.davidlukash.bankapp.migrated.ui.input.predefinedColors
import com.davidlukash.bankapp.migrated.viewmodels.CategoriesScreenViewModel
import kotlinx.coroutines.launch
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCategorySheet(scaffoldState: BottomSheetScaffoldState) {
    var key by remember { mutableStateOf(0) }

    key(key) {
        var categoryName by remember { mutableStateOf("") }
        val colorFocusRequester = remember { FocusRequester() }
        var createEnabled by remember { mutableStateOf(false) }
        val viewModel: CategoriesScreenViewModel = viewModel(factory = ViewModelFactory)
        val allCategories by viewModel.allCategoriesFlow.collectAsState(emptyList())
        val categoryNames = allCategories.map { it.name }
        var color by remember { mutableStateOf(predefinedColors[Random.nextInt(0, predefinedColors.size)]) }
        val coroutineScope = rememberCoroutineScope()


        BottomSheetLayout(
            contentSpacing = 8.dp,
            topBar = {
                Text("Create Category", modifier = Modifier.fillMaxWidth())
            },
            buttons = {
                TextButton(onClick = {
                    coroutineScope.launch {
                        scaffoldState.bottomSheetState.hide()
                        key += 1
                    }
                }) {
                    Text("Dismiss")
                }
                Button(onClick = {
                    coroutineScope.launch {
                        scaffoldState.bottomSheetState.hide()
                        key += 1
                    }
                    viewModel.addUpdateCategory(Category(name = categoryName, color = color))
                }, enabled = createEnabled) {
                    Text("Create")
                }
            }
        ) {
            TextField(
                value = categoryName,
                onValueChange = {
                    categoryName = it
                    createEnabled = categoryName.removePrefix(" ").removeSuffix(" ") == categoryName
                            && categoryName.isNotBlank()
                            && !categoryNames.contains(categoryName)
                },
                singleLine = true,
                label = { Text("Category Name") },
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (createEnabled)
                            colorFocusRequester.requestFocus()
                    }
                ),
                keyboardOptions = KeyboardOptions.Default.copy(
                    imeAction = ImeAction.Done
                ),
            )

            ColorPickerField(
                color,
                buttonFocusRequester = colorFocusRequester,
                label = {
                    Text("Category Color")
                }
            ) { color = it }
        }
    }
}