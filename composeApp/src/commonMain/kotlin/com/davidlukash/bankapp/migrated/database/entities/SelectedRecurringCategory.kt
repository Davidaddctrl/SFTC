package com.davidlukash.bankapp.migrated.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.davidlukash.bankapp.legacy.database.serializer.UUIDSerializer
import java.util.UUID
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "selected_recurring_categories",
    foreignKeys = [ForeignKey(
        entity = Category::class,
        parentColumns = ["name"],
        childColumns = ["name"],
        onDelete = ForeignKey.CASCADE
    ), ForeignKey(
        entity = RecurringTransaction::class,
        parentColumns = ["id"],
        childColumns = ["entry_uuid"],
        onDelete = ForeignKey.CASCADE
    )])
data class SelectedRecurringCategory(
    val name: String,
    @Serializable(with = UUIDSerializer::class)
    val entry_uuid: UUID,
    @Serializable(with = UUIDSerializer::class)
    @PrimaryKey()
    val id: UUID = UUID.randomUUID()
)

