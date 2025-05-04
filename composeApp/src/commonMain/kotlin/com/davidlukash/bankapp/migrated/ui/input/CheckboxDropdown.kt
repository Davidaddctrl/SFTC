package com.davidlukash.bankapp.migrated.ui.input

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import com.davidlukash.bankapp.migrated.database.entities.Category
import org.jetbrains.compose.resources.vectorResource
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckboxDropdown(
    selectedCategories: List<Category>,
    allCategories: List<Category>,
    setSelectedCategory: (Category, Boolean) -> Unit,
    createCategory: (Category) -> Unit,
    changeCategoryColor: (Category, Color) -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester = remember { FocusRequester() }
) {
    //TODO: Add delete category functionality
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
    ) {
        val selectedText by derivedStateOf {
            if (selectedCategories.isNotEmpty())
                selectedCategories.joinToString(", ") { it.name }
            else
                "Select Categories"
        }

        CheckboxTextField(
            selectedText,
            selectedCategories,
            modifier = modifier,
            focusRequester = focusRequester,
        ) { expanded = it }

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.width(280.dp)
        ) {
            CategoryList(
                categories = allCategories,
                selectedCategories = selectedCategories,
                setSelectedCategory = setSelectedCategory,
                changeCategoryColor = changeCategoryColor
            )
            CreateCategoryItem(allCategories, createCategory)
        }
    }
}

@Composable
fun CategoryList(
    categories: List<Category>,
    selectedCategories: List<Category>,
    setSelectedCategory: (Category, Boolean) -> Unit,
    changeCategoryColor: (Category, Color) -> Unit,
) {
    categories.forEach { category ->
        key(category) {
            var dialogOpen by remember { mutableStateOf(false) }
            if (dialogOpen) {
                ColorPickerPopup(
                    category.color,
                    closePopup = { dialogOpen = false },
                    setColor = { changeCategoryColor(category, it) },
                )
            }
            DropdownMenuItem(
                text = {
                    Text(category.name)
                },
                leadingIcon = {
                    Checkbox(
                        checked = selectedCategories.contains(category),
                        onCheckedChange = { selected ->
                            setSelectedCategory(category, selected)
                        }
                    )
                },
                trailingIcon = {
                    Surface(
                        modifier = Modifier.size(24.dp),
                        color = category.color,
                        shape = CircleShape,
                        onClick = { dialogOpen = true }
                    ) {}
                },
                onClick = {
                    setSelectedCategory(category, !selectedCategories.contains(category))
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExposedDropdownMenuBoxScope.CheckboxTextField(
    selectedText: String, selectedCategories: List<Category>,
    modifier: Modifier = Modifier, focusRequester: FocusRequester, setExpanded: (Boolean) -> Unit,
) {
    TextField(
        value = selectedText,
        readOnly = true,
        onValueChange = {},
        trailingIcon = {
            IconButton(onClick = { setExpanded(true) }) {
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
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                selectedCategories.forEach { category ->
                    Surface(
                        modifier = Modifier.size(12.dp),
                        color = category.color,
                        shape = CircleShape
                    ) {}
                }
                Text("Categories")
            }
        },
        modifier = modifier
            .menuAnchor(MenuAnchorType.PrimaryEditable)
            .focusRequester(focusRequester) // Apply the FocusRequester
            .clickable {
                focusRequester.requestFocus()
                setExpanded(true)
            } // Ensure focus is requested
    )
}

@Composable
fun CreateCategoryItem(allCategories: List<Category>, createCategory: (Category) -> Unit) {
    var dialogOpen by remember { mutableStateOf(false) }
    if (dialogOpen) {
        CreateCategoryDialog(allCategories, createCategory) { dialogOpen = false }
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
            dialogOpen = true
        }
    )
}

@Composable
fun CreateCategoryDialog(allCategories: List<Category>, createCategory: (Category) -> Unit, closeDialog: () -> Unit) {
    var categoryName by remember { mutableStateOf("") }
    val colorFocusRequester = remember { FocusRequester() }
    var createEnabled by remember { mutableStateOf(false) }
    val categoryNames = allCategories.map { it.name }
    var color by remember { mutableStateOf(predefinedColors[Random.nextInt(0, predefinedColors.size)]) }

    AlertDialog(
        icon = {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = null,
                modifier = Modifier.size(64.dp)
            )
        },
        onDismissRequest = {
            closeDialog()
        },
        confirmButton = {
            Button(onClick = {
                closeDialog()
                createCategory(Category(name = categoryName, color = color))
            }, enabled = createEnabled) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = {
                closeDialog()
            }) {
                Text("Dismiss")
            }
        },
        title = {
            Text("Create Category")
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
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
        })
}