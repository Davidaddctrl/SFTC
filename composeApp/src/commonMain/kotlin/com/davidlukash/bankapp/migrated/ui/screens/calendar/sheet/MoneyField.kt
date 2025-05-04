package com.davidlukash.bankapp.migrated.ui.screens.calendar.sheet

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.davidlukash.bankapp.migrated.database.TransactionType
import com.davidlukash.bankapp.migrated.ui.input.getSpecificGreen
import com.davidlukash.bankapp.migrated.ui.input.getSpecificRed
import com.davidlukash.bankapp.migrated.ui.input.moneyField

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MoneyField(
    moneyText: String,
    setMoneyText: (String) -> Unit,
    type: TransactionType,
    setType: (TransactionType) -> Unit,
    focusRequester: FocusRequester = remember { FocusRequester() },
    onNext: () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (
            type == TransactionType.EARNED
        ) 180f else 0f,
        animationSpec = tween(durationMillis = 500)
    )
    val tint by animateColorAsState(
        targetValue = if (type == TransactionType.SPENT) getSpecificRed() else getSpecificGreen(),
        animationSpec = tween(durationMillis = 500)
    )
    BasicTextField(
        value = moneyText,
        onValueChange = {
            setMoneyText(moneyField(it, moneyText).second)
        },
        textStyle = MaterialTheme.typography.headlineLarge.copy(
            fontWeight = FontWeight.Medium,
            color = tint
        ),
        modifier = Modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, shape = RoundedCornerShape(16.dp))
            .padding(8.dp).widthIn(min = BottomSheetDefaults.SheetMaxWidth / 3)
            .focusRequester(focusRequester),
        cursorBrush = SolidColor(tint),
        keyboardOptions = KeyboardOptions.Default.copy(
            keyboardType = KeyboardType.Decimal
        ),
        keyboardActions = KeyboardActions(
            onNext = { onNext() }
        ),
        decorationBox = { innerTextField ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Money", style = LocalTextStyle.current.copy(fontWeight = FontWeight.Medium))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "£", style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Medium,
                                color = tint
                            )
                        )
                        innerTextField()
                    }
                }
                IconButton(
                    onClick = {
                        setType(
                            when (type) {
                                TransactionType.EARNED -> TransactionType.SPENT
                                TransactionType.SPENT -> TransactionType.EARNED
                            }
                        )
                    }
                ) {
                    Icon(
                        Icons.Filled.ArrowDropDown,
                        null,
                        Modifier.rotate(
                            rotation
                        ).size(24.dp),
                        tint = tint
                    )
                }
            }
        }
    )
}