package com.davidlukash.bankapp

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.davidlukash.bankapp.entry.Entry
import com.davidlukash.bankapp.entry.EntryType
import com.davidlukash.bankapp.uuid.Uuid
import com.davidlukash.bankapp.uuid.UuidSerializer
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "entries")
data class DataEntry constructor(
    var money: Double,
    var description: String,
    var type: EntryType,
    @Serializable(with = LocalDateSerializer::class)
    var date: LocalDate,
    val cardName: String,
    @Serializable(with = UuidSerializer::class)
    @PrimaryKey()
    val id: Uuid = Uuid.random()
) {
    fun fromData() = Entry(money, description, type, date, cardName, id)
}
