package com.davidlukash.bankapp.migrated.ui.screens.categories

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.isLight
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.database.entities.Account
import com.davidlukash.bankapp.migrated.database.entities.Category
import com.davidlukash.bankapp.migrated.viewmodels.CategoriesScreenViewModel
import com.davidlukash.bankapp.migrated.viewmodels.HomeScreenViewModel

@Composable
fun DeleteCategoryDialog(category: Category, closeDialog: () -> Unit = {}) {
    val viewModel: CategoriesScreenViewModel = viewModel(factory = ViewModelFactory)
    val contentColor = if (category.color.isLight) Color.Black else Color.White
    AlertDialog(
        icon = { Icon(imageVector = Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(64.dp)) },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    color = category.color,
                    shape = CircleShape,
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 2.dp, horizontal = 8.dp)
                    ) {
                        Text(category.name, textAlign = TextAlign.Center, color = contentColor,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            ))
                    }
                }
                Text("This will delete this category but not any transactions associated with it.", textAlign = TextAlign.Center)
            }
        },
        title = {
            Text("Delete Category?", style = LocalTextStyle.current.copy(fontWeight = FontWeight.Medium))
        },
        confirmButton = {
            Button(
                onClick = {
                    closeDialog()
                    viewModel.deleteCategory(category)
                },
            ) {
                Text("Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = { closeDialog() }) {
                Text("Dismiss")
            }
        },
        onDismissRequest = {
            closeDialog()
        }
    )
}