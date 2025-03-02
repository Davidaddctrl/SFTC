package com.davidlukash.bankapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

open class SheetManager {
    @OptIn(ExperimentalMaterial3Api::class)
    lateinit var sheetState: BottomSheetScaffoldState
    var sheetContentState: MutableState<@Composable ColumnScope.() -> Unit> = mutableStateOf({})
    var sheetContent by sheetContentState

    @OptIn(ExperimentalMaterial3Api::class)
    fun show(coroutineScope: CoroutineScope, content: @Composable ColumnScope.() -> Unit) {
        coroutineScope.launch {
            show(content)
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    suspend fun show(content: @Composable ColumnScope.() -> Unit) {
        sheetContent = {
            Column(modifier = Modifier.fillMaxSize().background(BottomSheetDefaults.ContainerColor)) {
                content()
            }
        }
        sheetState.bottomSheetState.run {
            show()
            expand()
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    suspend fun hide() {
        sheetState.bottomSheetState.hide()
        sheetContent = {}
    }

    @OptIn(ExperimentalMaterial3Api::class)
    fun hide(coroutineScope: CoroutineScope) {
        coroutineScope.launch {
            hide()
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    operator fun invoke(
        modifier: Modifier = Modifier,
        sheetPeekHeight: Dp = BottomSheetDefaults.SheetPeekHeight,
        sheetMaxWidth: Dp = BottomSheetDefaults.SheetMaxWidth,
        sheetShape: Shape = BottomSheetDefaults.ExpandedShape,
        sheetContainerColor: Color = BottomSheetDefaults.ContainerColor,
        sheetContentColor: Color = contentColorFor(sheetContainerColor),
        sheetTonalElevation: Dp = 0.dp,
        sheetShadowElevation: Dp = BottomSheetDefaults.Elevation,
        sheetDragHandle: @Composable (() -> Unit)? = {  },
        sheetSwipeEnabled: Boolean = false,
        snackbarHost: @Composable (SnackbarHostState) -> Unit = { SnackbarHost(it) },
        containerColor: Color = BottomSheetDefaults.ContainerColor,
        contentColor: Color = contentColorFor(containerColor),
        content: @Composable (PaddingValues) -> Unit,
    ) {
        var sheetContent by remember { sheetContentState }
        sheetState = rememberBottomSheetScaffoldState(
            bottomSheetState = rememberStandardBottomSheetState(
                initialValue = SheetValue.Hidden,
                skipHiddenState = false
            )
        )
        BottomSheetScaffold(
            modifier = modifier,
            sheetPeekHeight = sheetPeekHeight,
            sheetMaxWidth = sheetMaxWidth,
            sheetShape = sheetShape,
            sheetContainerColor = sheetContainerColor,
            sheetContentColor = sheetContentColor,
            sheetTonalElevation = sheetTonalElevation,
            sheetShadowElevation = sheetShadowElevation,
            sheetDragHandle = sheetDragHandle,
            sheetSwipeEnabled = sheetSwipeEnabled,
            snackbarHost = snackbarHost,
            containerColor = containerColor,
            contentColor = contentColor,
            content = content,
            scaffoldState = sheetState,
            sheetContent = sheetContent
        )
    }
}