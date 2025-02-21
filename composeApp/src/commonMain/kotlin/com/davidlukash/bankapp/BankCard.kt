package com.davidlukash.bankapp

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "bank_cards")
data class BankCard(
    @PrimaryKey() val name: String,
)

