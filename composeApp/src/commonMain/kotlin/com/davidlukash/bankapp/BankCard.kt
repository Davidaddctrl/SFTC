package com.davidlukash.bankapp

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "bankCards")
data class BankCard(
    @PrimaryKey() val name: String,
)

