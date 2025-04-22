package com.davidlukash.bankapp.migrated.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "settings")
data class Settings(
    val all_ip_addresses_visible: Boolean = false,
    val dark_theme_enabled: Boolean = false,
    @PrimaryKey val id: Int = 1, // Ensures only one row exists
)
