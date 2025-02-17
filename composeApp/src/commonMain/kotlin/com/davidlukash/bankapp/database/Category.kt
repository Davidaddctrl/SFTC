package com.davidlukash.bankapp.database

import androidx.compose.ui.graphics.Color
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "categories")
data class Category(
    @PrimaryKey
    val name: String,
    @Serializable(with = ColorSerializer::class)
    val color: Color
)
