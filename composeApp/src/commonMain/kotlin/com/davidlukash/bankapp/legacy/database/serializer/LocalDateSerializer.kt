package com.davidlukash.bankapp.legacy.database.serializer

import kotlinx.datetime.LocalDate
import kotlinx.datetime.format
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

object LocalDateSerializer : KSerializer<LocalDate> {
    private val formatter = LocalDate.Formats.ISO

    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("LocalDate", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: LocalDate) {
        encoder.encodeString(value.format(formatter))  // Serialize LocalDate to string
    }

    override fun deserialize(decoder: Decoder): LocalDate {
        val string = decoder.decodeString()  // Deserialize string to LocalDate
        return LocalDate.Companion.parse(string, formatter)
    }
}