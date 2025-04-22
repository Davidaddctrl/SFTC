package com.davidlukash.bankapp.legacy.database.serializer

import androidx.compose.ui.graphics.Color
import com.davidlukash.bankapp.legacy.ui.category.predefinedColors
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

object ColorSerializer : KSerializer<Color> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("Color", PrimitiveKind.LONG)

    override fun serialize(encoder: Encoder, color: Color) {
        encoder.encodeLong(predefinedColors.indexOf(color).toLong())
    }

    override fun deserialize(decoder: Decoder): Color {
        return predefinedColors[decoder.decodeLong().toInt()]
    }
}