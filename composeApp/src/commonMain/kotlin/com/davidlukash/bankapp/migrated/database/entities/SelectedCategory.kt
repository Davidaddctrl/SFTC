package com.davidlukash.bankapp.migrated.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.davidlukash.bankapp.legacy.database.serializer.UUIDSerializer
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
@Entity(tableName = "selected_categories",
    foreignKeys = [ForeignKey(
        entity = Category::class,
        parentColumns = ["name"],
        childColumns = ["name"],
        onDelete = ForeignKey.CASCADE
    ), ForeignKey(
        entity = Transaction::class,
        parentColumns = ["id"],
        childColumns = ["entry_uuid"],
        onDelete = ForeignKey.CASCADE
    )])
data class SelectedCategory(
    val name: String,
    @Serializable(with = UUIDSerializer::class)
    val entry_uuid: UUID,
    @Serializable(with = UUIDSerializer::class)
    @PrimaryKey()
    val id: UUID = UUID.randomUUID()
)

