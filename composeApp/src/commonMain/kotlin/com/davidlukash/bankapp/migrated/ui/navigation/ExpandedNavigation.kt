package com.davidlukash.bankapp.migrated.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DrawerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun ExpandedNavigation(navController: NavController, drawerState: DrawerState, navigationData: List<NavigationItemData>) {
    Surface(shape = RoundedCornerShape(32.dp), modifier = Modifier.padding(12.dp).shadow(4.dp, shape = RoundedCornerShape(32.dp))) {
        Row {
            ModalDrawerSheet(
                Modifier.fillMaxHeight().width(240.dp),
                drawerContainerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(modifier = Modifier.fillMaxHeight().padding(6.dp)) {
                    DrawerSheet(navController, drawerState, navigationData)
                }
            }
        }
    }
}