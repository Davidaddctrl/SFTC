package com.davidlukash.bankapp.database.entry

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.davidlukash.bankapp.BankCard
import com.davidlukash.bankapp.LocalDateSerializer
import com.davidlukash.bankapp.uuid.UUIDSerializer
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
@Entity(tableName = "entries", foreignKeys = [ForeignKey(
    entity = BankCard::class,
    parentColumns = ["name"],
    childColumns = ["card_name"],
    onDelete = ForeignKey.CASCADE
)])
data class Transaction(
    var money: Double,
    var description: String,
    var type: EntryType,
    @Serializable(with = LocalDateSerializer::class)
    var date: LocalDate,
    val card_name: String,
    @Serializable(with = UUIDSerializer::class)
    @PrimaryKey()
    val id: UUID = UUID.randomUUID()
)
