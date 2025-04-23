package com.davidlukash.bankapp.legacy.ui.category

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import bankappcompose.composeapp.generated.resources.Res
import bankappcompose.composeapp.generated.resources.category
import com.davidlukash.bankapp.legacy.categoryDao
import com.davidlukash.bankapp.legacy.ui.manager.GlobalAlertManager
import com.davidlukash.bankapp.migrated.database.entities.Category
import com.davidlukash.bankapp.legacy.dispatchIO
import com.davidlukash.bankapp.legacy.ui.screen.TransactionsScreen
import com.davidlukash.bankapp.migrated.ui.input.SimpleColorPicker
import com.davidlukash.bankapp.migrated.ui.input.predefinedColors
import org.jetbrains.compose.resources.vectorResource
import kotlin.collections.find
import kotlin.collections.forEach

fun addCategoryDialog(onChange: () -> Unit) {
    GlobalAlertManager.show {
        val categories by remember { categoryDao.getAll() }.collectAsState(initial = emptyList())
        var categoryName by remember { mutableStateOf("") }
        val createDialogRequester = remember { FocusRequester() }
        AlertDialog(onDismissRequest = { close() }, confirmButton = {
            Button(onClick = {
                if (categories.any { it.name == categoryName }) {
                    openBasicMessageDialog(
                        "Already Exists",
                        "This category already exists",
                        hasDismiss = true
                    )
                } else {
                    val categoriesColors = categories.map { it.color }.toMutableList()
                    val colors = predefinedColors.toMutableList()
                    colors.removeAll(categoriesColors)
                    val color = (colors.firstOrNull() ?: predefinedColors.random())
                    dispatchIO {
                        categoryDao.insert(
                            Category(
                                categoryName,
                                color
                            )
                        )
                    }
                    onChange.invoke()
                    close()
                }
            }, modifier = Modifier.focusRequester(createDialogRequester)) {
                Text("Add")
            }
        }, dismissButton = {
            TextButton(onClick = {
                close()
            }) {
                Text("Cancel")
            }
        }, title = {
            Text("Add Category")
        }, text = {
            TextField(
                value = categoryName,
                onValueChange = { categoryName = it.replace("\n", "").replace("\r", "") },
                singleLine = true,
                label = { Text("Category Name") },
                keyboardActions = KeyboardActions(
                    onDone = {
                        createDialogRequester.requestFocus()
                    }
                ),
                keyboardOptions = KeyboardOptions.Default.copy(
                    imeAction = ImeAction.Done
                )
            )
        })
    }
}

fun changeColorDialog(color: Color, name: String, setColor: (Color) -> Unit) {
    GlobalAlertManager.show {
        var selectedColor by remember { mutableStateOf(color) }
        AlertDialog(
            onDismissRequest = {
                close()
                selectedColor = color
            },
            title = {
                Text("Pick Color")
            },
            text = {
                SimpleColorPicker(selectedColor = selectedColor) {
                    selectedColor = it
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        close()
                        setColor(selectedColor)
                        dispatchIO {
                            categoryDao.update(
                                Category(
                                    name,
                                    selectedColor
                                )
                            )
                        }
                    }
                ) {
                    Text("Select")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    close()
                    selectedColor = color
                }) {
                    Text("Close")
                }
            }
        )
    }
}

fun confirmDeleteDialog(name: String, onChange: () -> Unit = {}) {
    GlobalAlertManager.show {
        AlertDialog(
            onDismissRequest = {
                close()
            },
            confirmButton = {
                Button(
                    onClick = {
                        dispatchIO {
                            categoryDao.deleteByName(name)
                            onChange.invoke()
                            TransactionsScreen.categoryOptions =
                                TransactionsScreen.categoryOptions.filter { it.name != name }.toSet()
                        }
                        close()
                    }
                ) {
                    Text("Delete")
                }
            },
            title = { Text(text = "Are you sure?") },
            text = { Text(text = "Are you sure you want to delete this category?") },
            dismissButton = {
                TextButton(
                    onClick = {
                        close()
                    }
                ) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}


@Composable
fun AddCategoryItem(onChange: () -> Unit = {}) {
    DropdownMenuItem(
        text = {
            Text("Add Category")
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Category",
                modifier = Modifier.padding(12.dp)
            )
        },
        onClick = {
            addCategoryDialog(onChange)
        }
    )
}

@Composable
fun RecurringCheckboxItem(
    category: Category,
    colorState: MutableState<Color>,
    selectedCategoriesState: MutableState<List<Category>>,
    onChange: (List<Category>) -> Unit = {},
) {
    var color by remember { colorState }
    var selectedCategories by remember { selectedCategoriesState }
    DropdownMenuItem(
        leadingIcon = {
            Checkbox(
                checked = selectedCategories.contains(category),
                onCheckedChange = { isChecked ->
                    if (isChecked) {
                        if (!selectedCategories.contains(category)) {
                            selectedCategories = selectedCategories + category
                        }
                    } else {
                        selectedCategories = selectedCategories - category
                    }
                    onChange.invoke(selectedCategories)
                }
            )
        },
        text = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = category.name)
            }
        },
        trailingIcon = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {
                    confirmDeleteDialog(category.name)
                }) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Remove")
                }
                Surface(
                    modifier = Modifier.size(24.dp).clickable {
                        changeColorDialog(
                            color,
                            category.name
                        ) {
                            color = it
                        }
                    },
                    color = color,
                    shape = RoundedCornerShape(6.dp)
                ) {}
            }
        },
        onClick = {
            selectedCategories = if (!selectedCategories.contains(category)) {
                selectedCategories + category
            } else {
                selectedCategories - category
            }
            onChange.invoke(selectedCategories)
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun RawCategoryDropdown(
    selectedCategoriesState: MutableState<List<Category>>,
    onChange: (List<Category>) -> Unit = {},
) {
    val categories by remember { categoryDao.getAll() }.collectAsState(initial = emptyList())
    var selectedCategories by remember { selectedCategoriesState }
    var expanded by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() } // Initialize FocusRequester

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
    ) {
        val selectedText = selectedCategories.joinToString(", ") { it.name }

        TextField(
            value = if (selectedText.isNotEmpty()) selectedText else "Select Categories",
            readOnly = true,
            onValueChange = {},
            trailingIcon = {
                IconButton(onClick = { expanded = true }) {
                    Icon(
                        vectorResource(Res.drawable.category),
                        contentDescription = "Category",
                        modifier = Modifier.size(24.dp)
                    )
                }
            },
            label = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    selectedCategories.forEach { category ->
                        Surface(
                            modifier = Modifier.size(12.dp),
                            color = categories.find { it.name == category.name }?.color ?: Color.White,
                            shape = RoundedCornerShape(3.dp)
                        ) {}
                    }
                    Text("Categories")
                }
            },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryEditable)
                .focusRequester(focusRequester) // Apply the FocusRequester
                .clickable {
                    focusRequester.requestFocus()
                    expanded = true
                } // Ensure focus is requested
        )

        // Dropdown Menu
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.width(280.dp)
        ) {
            categories.forEach { category ->
                key(category.name) {
                    RecurringCheckboxItem(category, mutableStateOf(category.color), selectedCategoriesState, onChange)
                }
            }
            AddCategoryItem()

        }
    }
}