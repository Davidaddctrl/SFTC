package com.davidlukash.bankapp.migrated.ui.screens.categories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.database.entities.Category
import com.davidlukash.bankapp.migrated.ui.input.ColorPickerPopup
import com.davidlukash.bankapp.migrated.viewmodels.CategoriesScreenViewModel

@Composable
fun CategoryItem(category: Category) {
    var dialogOpened by remember { mutableStateOf(false) }
    var popupOpened by remember { mutableStateOf(false) }
    val viewModel: CategoriesScreenViewModel = viewModel(factory = ViewModelFactory)
    if (dialogOpened)
        DeleteCategoryDialog(category) { dialogOpened = false }
    if (popupOpened)
        ColorPickerPopup(
            category.color,
            closePopup = { popupOpened = false },
        ) {
            viewModel.addUpdateCategory(category.copy(color = it))
        }
    Card(
        elevation = CardDefaults.cardElevation(8.dp),
        modifier = Modifier.height(64.dp),
        shape = CircleShape
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxHeight(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier.size(32.dp),
                shape = CircleShape,
                color = category.color,
                onClick = { popupOpened = true }
            ) {}
            Text(category.name, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold))
            Spacer(modifier = Modifier.weight(1f))
            IconButton(
                onClick = { dialogOpened = true },
            ) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Delete"
                )
            }
        }
    }
}