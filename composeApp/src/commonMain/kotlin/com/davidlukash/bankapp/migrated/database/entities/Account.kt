package com.davidlukash.bankapp.migrated.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "bank_cards")
data class Account(
    @PrimaryKey() val name: String,
)