package com.davidlukash.bankapp.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "settings")
data class Settings(
    val all_ip_addresses_visible: Boolean = false,
    @PrimaryKey val id: Int = 1, // Ensures only one row exists
)
