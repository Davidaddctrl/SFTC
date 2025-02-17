package com.davidlukash.bankapp

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import bankappcompose.composeapp.generated.resources.Res
import bankappcompose.composeapp.generated.resources.category
import com.davidlukash.bankapp.database.Category
import com.davidlukash.bankapp.database.SelectedCategory
import com.davidlukash.bankapp.entry.Entry
import com.davidlukash.bankapp.screens.Screens.transactionsScreen
import org.jetbrains.compose.resources.imageResource
import java.util.Map.entry

fun addCategoryDialog(onChange: () -> Unit) {
    AlertManager.show {
        val categories by remember { db.categoryDao().getAllCategories() }.collectAsState(initial = emptyList())
        var categoryName by remember { mutableStateOf("") }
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
                        db.categoryDao().insert(
                            Category(
                                categoryName,
                                color
                            )
                        )
                    }
                    onChange.invoke()
                    close()
                }
            }) {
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
                label = { Text("Category Name") })
        })
    }
}

fun changeColorDialog(color: Color, name: String, setColor: (Color) -> Unit) {
    AlertManager.show {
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
                            db.categoryDao().update(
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

fun confirmDeleteDialog(name: String, onChange: () -> Unit, ) {
    AlertManager.show {
        AlertDialog(
            onDismissRequest = {
                close()
            },
            confirmButton = {
                Button(
                    onClick = {
                        dispatchIO {
                            db.categoryDao().delete(name)
                            db.selectedCategoryDao().deleteByName(name)
                            onChange.invoke()
                            transactionsScreen.categoryOptions.removeIf { it.name == name }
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun CheckboxDropdown(entry: Entry, onChange: () -> Unit = {}) {
    val categories by remember { db.categoryDao().getAllCategories() }.collectAsState(initial = emptyList())
    val selectedCategories by remember {
        db.selectedCategoryDao().getByEntryUuid(entry.id)
    }.collectAsState(initial = emptyList())
    var expanded by remember { mutableStateOf(false) }

    Column {
        val selectedText = selectedCategories.joinToString(", ") { it.name }

        OutlinedTextField(
            value = if (selectedText.isNotEmpty()) selectedText else "Select Categories",
            readOnly = true,
            onValueChange = {},
            trailingIcon = {
                IconButton(onClick = { expanded = true }) {
                    Icon(
                        imageResource(Res.drawable.category),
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
                }
            }
        )

        // Dropdown Menu
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Color.White).width(280.dp)
        ) {
            categories.forEach { (name, thisColor) ->
                var color by remember { mutableStateOf(thisColor) }

                DropdownMenuItem(
                    leadingIcon = {
                        Checkbox(
                            checked = selectedCategories.any { it.name == name },
                            onCheckedChange = { isChecked ->
                                if (isChecked) {
                                    if (!selectedCategories.any { it.name == name }) {
                                        val selectedCategory = SelectedCategory(
                                            name = name,
                                            entryUuid = entry.id
                                        )
                                        dispatchIO {
                                            db.selectedCategoryDao().insert(
                                                selectedCategory
                                            )
                                        }
                                    }
                                } else {
                                    val selectedCategory = selectedCategories.find { it.name == name }
                                    if (selectedCategory != null) {
                                        dispatchIO {
                                            db.selectedCategoryDao().delete(
                                                selectedCategory
                                            )
                                        }
                                    }
                                }
                                onChange.invoke()
                            }
                        )
                    },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = name)
                        }
                    },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = {
                                confirmDeleteDialog(name, onChange)
                            }) {
                                Icon(imageVector = Icons.Default.Close, contentDescription = "Remove")
                            }
                            Surface(
                                modifier = Modifier.size(24.dp).clickable {
                                    changeColorDialog(
                                        color,
                                        name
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
                        dispatchIO {
                            if (!selectedCategories.any { it.name == name }) {
                                db.selectedCategoryDao().insert(
                                    SelectedCategory(
                                        name = name,
                                        entryUuid = entry.id
                                    )
                                )
                            } else {
                                db.selectedCategoryDao().delete(selectedCategories.first { it.name == name })
                            }
                            onChange.invoke()
                        }
                    },
                )
            }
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
    }

}