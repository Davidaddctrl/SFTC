package com.davidlukash.bankapp.migrated.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController

data class NavigationItemData(
    val screen: Any,
    val filledIcon: ImageVector,
    val outlinedIcon: ImageVector,
    val label: String,
)
