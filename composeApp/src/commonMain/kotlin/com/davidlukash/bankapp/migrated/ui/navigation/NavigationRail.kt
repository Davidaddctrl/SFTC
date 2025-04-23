package com.davidlukash.bankapp.migrated.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import bankappcompose.composeapp.generated.resources.Res
import bankappcompose.composeapp.generated.resources.bank
import com.davidlukash.bankapp.migrated.ui.Screen
import org.jetbrains.compose.resources.painterResource

@Composable
fun NavigationRail(navController: NavController, navigationData: List<NavigationItemData>) {
    Surface(shape = CircleShape, modifier = Modifier.padding(12.dp).shadow(4.dp, shape = CircleShape)) {
        Row {
            NavigationRail(modifier = Modifier.fillMaxHeight().width(100.dp).padding(6.dp)) {
                Icon(
                    painter = painterResource(Res.drawable.bank),
                    contentDescription = null,
                    modifier = Modifier.size(60.dp).padding(8.dp),
                    tint = LocalContentColor.current
                )
                HorizontalDivider()
                navigationData.forEach { navigationData ->
                    navigationData.RailItem(navController)
                }
            }
        }
    }
}