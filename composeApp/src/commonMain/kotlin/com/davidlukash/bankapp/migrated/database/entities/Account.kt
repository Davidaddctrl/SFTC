package com.davidlukash.bankapp.migrated.database.entities

import androidx.compose.ui.graphics.Color
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.davidlukash.bankapp.migrated.serializers.ColorSerializer
import com.davidlukash.bankapp.migrated.ui.input.predefinedColors
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "bank_cards")
data class Account(
    @PrimaryKey() val name: String,
    @Serializable(with = ColorSerializer::class)
    val color: Color = predefinedColors[0]
)