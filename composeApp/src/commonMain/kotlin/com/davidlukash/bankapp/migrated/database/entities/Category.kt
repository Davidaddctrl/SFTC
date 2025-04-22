package com.davidlukash.bankapp.migrated.database.entities

import androidx.compose.ui.graphics.Color
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.davidlukash.bankapp.legacy.database.serializer.ColorSerializer
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "categories")
data class Category(
    @PrimaryKey
    val name: String,
    @Serializable(with = ColorSerializer::class)
    val color: Color
)
