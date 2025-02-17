package com.davidlukash.bankapp
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format
import kotlinx.serialization.*
import kotlinx.serialization.descriptors.*
import kotlinx.serialization.encoding.*

object LocalDateSerializer : KSerializer<LocalDate> {
    private val formatter = LocalDate.Formats.ISO

    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("LocalDate", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: LocalDate) {
        encoder.encodeString(value.format(formatter))  // Serialize LocalDate to string
    }

    override fun deserialize(decoder: Decoder): LocalDate {
        val string = decoder.decodeString()  // Deserialize string to LocalDate
        return LocalDate.parse(string, formatter)
    }
}
