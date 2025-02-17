package com.davidlukash.bankapp.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.davidlukash.bankapp.uuid.Uuid
import com.davidlukash.bankapp.uuid.UuidSerializer
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "selectedCategories")
data class SelectedCategory(
    val name: String,
    @Serializable(with = UuidSerializer::class)
    val entryUuid: Uuid,
    @Serializable(with = UuidSerializer::class)
    @PrimaryKey()
    val id: Uuid = Uuid.random()
)

