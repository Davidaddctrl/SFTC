package com.davidlukash.bankapp.legacy.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "bank_cards")
data class Account(
    @PrimaryKey() val name: String,
)