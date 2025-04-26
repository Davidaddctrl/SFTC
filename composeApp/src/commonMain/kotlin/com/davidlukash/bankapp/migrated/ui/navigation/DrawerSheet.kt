package com.davidlukash.bankapp.migrated.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import bankappcompose.composeapp.generated.resources.Res
import bankappcompose.composeapp.generated.resources.bank
import com.davidlukash.bankapp.migrated.ui.Screen
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

@Composable
fun DrawerSheet(navController: NavController, drawerState: DrawerState, navigationData: List<NavigationItemData>) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().height(64.dp)
    ) {
        Text(
            "Simple Finance\nTake Control",
            modifier = Modifier.padding(horizontal = 4.dp).weight(1f),
            textAlign = TextAlign.Center,
            style = LocalTextStyle.current.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        )
        Icon(
            painter = painterResource(Res.drawable.bank),
            contentDescription = null,
            modifier = Modifier.size(60.dp).padding(end = 16.dp).align(Alignment.Bottom),
            tint = LocalContentColor.current
        )
    }
    HorizontalDivider()
    Spacer(modifier = Modifier.height(4.dp))
    navigationData.forEach { navigationData ->
        navigationData.DrawerItem(drawerState, navController)
    }
}