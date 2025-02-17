package com.davidlukash.bankapp

import androidx.room.TypeConverter
import com.davidlukash.bankapp.uuid.Uuid
import kotlinx.datetime.LocalDate
import kotlinx.datetime.toJavaLocalDate
import kotlinx.datetime.toKotlinLocalDate
import java.time.Instant
import java.time.ZoneId

class Converters {
    @TypeConverter
    fun fromLocalDate(date: LocalDate?): Long? {
        return date!!.toJavaLocalDate().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    @TypeConverter
    fun toLocalDate(value: Long?): LocalDate? {
        return value?.let { Instant.ofEpochMilli(value).atZone(ZoneId.systemDefault()).toLocalDate().toKotlinLocalDate() }
    }

    @TypeConverter
    fun fromUUID(uuid: Uuid?): String? {
        return uuid?.toString()
    }

    @TypeConverter
    fun toUUID(value: String?): Uuid? {
        return value?.let { Uuid.fromString(value) }
    }
}