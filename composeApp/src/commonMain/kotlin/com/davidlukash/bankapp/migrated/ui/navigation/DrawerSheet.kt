package com.davidlukash.bankapp.migrated.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.DrawerState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import bankappcompose.composeapp.generated.resources.Res
import bankappcompose.composeapp.generated.resources.bank
import com.davidlukash.bankapp.legacy.ui.drawerState
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.vectorResource
import androidx.compose.runtime.getValue
import androidx.navigation.toRoute
import com.davidlukash.bankapp.migrated.ui.Screen
import kotlin.reflect.jvm.jvmName

@Composable
fun DrawerSheet(navController: NavController, drawerState: DrawerState) {
    ModalDrawerSheet(Modifier.fillMaxHeight().padding(4.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Simple Finance - Take Control", modifier = Modifier.padding(16.dp))
            Icon(
                painter = painterResource(Res.drawable.bank),
                contentDescription = null,
                modifier = Modifier.size(60.dp).padding(end = 16.dp),
                tint = Color.Black
            )
        }
        HorizontalDivider()
        val coroutineScope = rememberCoroutineScope()
        val backStackEntry by navController.currentBackStackEntryAsState()
        NavigationDrawerItem(
            icon = {
                Icon(
                    Icons.Default.Home,
                    contentDescription = "Home",
                    modifier = Modifier.size(24.dp)
                )
            },
            label = { Text(text = "Home", maxLines = 1, overflow = TextOverflow.Ellipsis) },
            selected = backStackEntry?.destination?.route == Screen.HomeScreen::class.qualifiedName,
            onClick = {
                navController.navigate(Screen.HomeScreen)
                coroutineScope.launch {
                    drawerState.close()
                }
            }
        )
    }
}