package com.davidlukash.bankapp.migrated.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.davidlukash.bankapp.migrated.serializers.LocalDateSerializer
import com.davidlukash.bankapp.migrated.database.TransactionType
import com.davidlukash.bankapp.migrated.serializers.UUIDSerializer
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
@Entity(tableName = "entries", foreignKeys = [ForeignKey(
    entity = Account::class,
    parentColumns = ["name"],
    childColumns = ["card_name"],
    onDelete = ForeignKey.CASCADE
)])
data class Transaction(
    var money: Double,
    var description: String,
    var type: TransactionType,
    @Serializable(with = LocalDateSerializer::class)
    var date: LocalDate,
    val card_name: String,
    val notes: String = "",
    @Serializable(with = UUIDSerializer::class)
    @PrimaryKey()
    val id: UUID = UUID.randomUUID()
)