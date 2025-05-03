package com.davidlukash.bankapp.migrated.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.Button
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.davidlukash.bankapp.migrated.ui.input.ColorPickerField
import kotlinx.coroutines.launch
@Composable
fun BottomSheetLayout(
    contentSpacing: Dp = 16.dp,
    topBar: @Composable RowScope.() -> Unit,
    buttons: @Composable RowScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize().background(color = MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(16.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        topBar = {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                CompositionLocalProvider(
                    LocalTextStyle provides MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                ) {
                    topBar()
                }
            }
        },
        bottomBar = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp, alignment = Alignment.End),
                modifier = Modifier.fillMaxWidth()
            ) {
                buttons()
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding).fillMaxWidth().padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(contentSpacing)
        ) {
            content()
        }
    }
}