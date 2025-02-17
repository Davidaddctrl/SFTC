package com.davidlukash.bankapp.entry

import com.davidlukash.bankapp.LocalDateSerializer
import com.davidlukash.bankapp.uuid.Uuid
import com.davidlukash.bankapp.uuid.UuidSerializer
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
data class Entry(
    var money: Double,
    var description: String,
    var type: EntryType,
    @Serializable(with = LocalDateSerializer::class) var date: LocalDate,
    val cardName: String,
    @Serializable(with = UuidSerializer::class) val id: Uuid = Uuid.random()
)
