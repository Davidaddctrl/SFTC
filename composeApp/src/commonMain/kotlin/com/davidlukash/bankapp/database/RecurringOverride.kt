package com.davidlukash.bankapp.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.davidlukash.bankapp.BankCard
import com.davidlukash.bankapp.LocalDateSerializer
import com.davidlukash.bankapp.uuid.UUIDSerializer
import java.util.UUID
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "recurring_overrides",
    foreignKeys = [ForeignKey(
        entity = RecurringTransaction::class,
        parentColumns = ["id"],
        childColumns = ["transaction_uuid"],
        onDelete = ForeignKey.CASCADE
    ),
    ForeignKey(
        entity = BankCard::class,
        parentColumns = ["name"],
        childColumns = ["bank_card"],
        onDelete = ForeignKey.CASCADE
    )]
)
class RecurringOverride(
    var money: Double? = null,
    @Serializable(with = LocalDateSerializer::class)
    val date: LocalDate,
    @Serializable(with = LocalDateSerializer::class)
    var new_date: LocalDate? = null,
    var enabled: Boolean? = null,
    @Serializable(with = UUIDSerializer::class)
    val transaction_uuid: UUID,
    val bank_card: String,
    @PrimaryKey()
    @Serializable(with = UUIDSerializer::class)
    val id: UUID = UUID.randomUUID() // No Override
)