package com.davidlukash.bankapp.migrated.database

import androidx.compose.ui.graphics.Color
import androidx.room.TypeConverter
import com.davidlukash.bankapp.migrated.ui.input.predefinedColors
import kotlinx.datetime.LocalDate
import kotlinx.datetime.toJavaLocalDate
import kotlinx.datetime.toKotlinLocalDate
import java.time.Instant
import java.time.ZoneId
import java.util.UUID

class Converters {
    @TypeConverter
    fun fromLocalDate(date: LocalDate?): Long? {
        return date?.toJavaLocalDate()?.atStartOfDay(ZoneId.systemDefault())?.toInstant()?.toEpochMilli()
    }

    @TypeConverter
    fun toLocalDate(value: Long?): LocalDate? {
        return value?.let { Instant.ofEpochMilli(value).atZone(ZoneId.systemDefault()).toLocalDate().toKotlinLocalDate() }
    }

    @TypeConverter
    fun fromUUID(uuid: UUID?): String? {
        return uuid?.toString()
    }

    @TypeConverter
    fun toUUID(value: String?): UUID? {
        return value?.let { UUID.fromString(value) }
    }

    @TypeConverter
    fun fromColor(color: Color?): Long? {
        if (color == null) {
            return null
        }
        return predefinedColors.indexOf(color).toLong()
    }

    @TypeConverter
    fun toColor(color: Long?): Color? {
        if (color == null) {
            return null
        }
        return predefinedColors.getOrNull(color.toInt()) ?: predefinedColors[0]
    }
}