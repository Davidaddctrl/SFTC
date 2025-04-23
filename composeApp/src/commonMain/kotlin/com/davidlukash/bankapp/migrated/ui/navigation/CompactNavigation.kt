package com.davidlukash.bankapp.migrated.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DrawerState
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavHostController

@Composable
fun CompactNavigation(navController: NavController, drawerState: DrawerState, navigationData: List<NavigationItemData>) {
    ModalDrawerSheet(Modifier.fillMaxHeight().width(300.dp)) {
        Column(modifier = Modifier.fillMaxHeight().padding(6.dp)) {
            DrawerSheet(navController, drawerState, navigationData)
        }
    }
}