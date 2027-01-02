/*
 * Copyright 2027 mcbabo
 * SPDX-License-Identifier: Apache-2.0
 */

package app.grapheneos.deskclock.core.util

import android.net.Uri
import androidx.core.net.toUri
import androidx.room.TypeConverter
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

/**
 * Room type converter for [Uri] objects.
 */
class UriConverter {
    @TypeConverter
    fun fromString(value: String?): Uri? {
        return value?.toUri()
    }

    @TypeConverter
    fun uriToString(uri: Uri?): String? {
        return uri?.toString()
    }
}

/**
 * Kotlin Serialization serializer for [Uri] objects.
 */
object UriSerializer : KSerializer<Uri> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("Uri", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: Uri) {
        encoder.encodeString(value.toString())
    }

    override fun deserialize(decoder: Decoder): Uri {
        return decoder.decodeString().toUri()
    }
}

/**
 * Enumeration of URI schemes used within the application.
 */
enum class UriScheme(val value: String) {
    RESOURCE("android.resource"),
    FILE("file"),
    CONTENT("content");

    companion object {
        fun from(scheme: String?): UriScheme? = entries.find { it.value == scheme }
    }
}

val Uri.uriScheme: UriScheme? get() = UriScheme.from(scheme)
