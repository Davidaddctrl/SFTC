package com.davidlukash.bankapp.migrated.ui.screens.categories

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen() {
    val scaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = rememberStandardBottomSheetState(
            skipHiddenState = false,
            initialValue = SheetValue.Hidden
        )
    )
    BottomSheetScaffold(
        sheetContent = {
            AddCategorySheet(scaffoldState)
        },
        scaffoldState = scaffoldState,
        topBar = {
            TopBar()
        },
        modifier = Modifier.fillMaxSize().padding(16.dp),
        containerColor = Color.Transparent
    ) { innerPadding ->
        MainContent(innerPadding, scaffoldState)
    }
}