package com.davidlukash.bankapp.migrated.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.davidlukash.bankapp.migrated.serializers.LocalDateSerializer
import com.davidlukash.bankapp.migrated.database.RecurringType
import com.davidlukash.bankapp.migrated.database.TransactionType
import com.davidlukash.bankapp.migrated.serializers.UUIDSerializer
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
@Entity(
    tableName = "recurring_transactions",
    foreignKeys = [
        ForeignKey(
            entity = Account::class,
            parentColumns = ["name"],
            childColumns = ["card_name"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class RecurringTransaction(
    val money: Double,
    // on day date can be overridden
    // on day it can be disabled
    val description: String, // No Override
    val type: TransactionType, // No Override
    @Serializable(with = LocalDateSerializer::class)
    val date: LocalDate, // No Override
    val recurring_type: RecurringType, // No Override
    val end_date_enabled: Boolean, // No Override
    @Serializable(with = LocalDateSerializer::class)
    val end_date: LocalDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date, // No Override
    val card_name: String, // No Override
    val notes: String = "",
    @PrimaryKey
    @Serializable(with = UUIDSerializer::class)
    val id: UUID = UUID.randomUUID() // No Override
)
