package com.davidlukash.bankapp

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "bankCards")
data class DataBankCard(
    @PrimaryKey() val name: String,
) {
    fun fromData(): BankCard = BankCard(name = name)
}
