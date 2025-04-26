package com.davidlukash.bankapp.migrated.ui.screens.homescreen

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.viewmodels.HomeScreenViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAccountCard(scaffoldState: BottomSheetScaffoldState) {
    val interactionSource = remember { MutableInteractionSource() }
    // Observe the pressed state
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val iconSize by animateDpAsState(
        targetValue = if (isHovered || isPressed) 64.dp else 48.dp,
        label = "IconSizeAnimation"
    )
    val coroutineScope = rememberCoroutineScope()

    OutlinedCard(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.shadow(8.dp, RoundedCornerShape(16.dp)).height(150.dp).widthIn(min = 300.dp),
        onClick = {
            coroutineScope.launch {
                scaffoldState.bottomSheetState.expand()
            }
        },
        interactionSource = interactionSource,
    ) {
        Column(
            modifier = Modifier.fillMaxSize().align(Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val contentColor = LocalContentColor.current
            Box(
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Add Account",
                    modifier = Modifier.size(
                        iconSize
                    ).align(Alignment.Center),
                    tint = contentColor
                )
            }
        }
    }
}