package com.alexrdclement.mediaplayground.media.model

import kotlinx.serialization.Serializable

@Serializable
sealed interface MediaMetadata {
    val mimeType: String?
    val extension: String

    @Serializable
    data class Audio(
        override val mimeType: String?,
        override val extension: String,
        val title: String?,
        val sampleRate: Int,
        val durationUs: Long?,
        val channelCount: Int?,
        val bitRate: Int?,
        val bitDepth: Int?,
        val trackNumber: Int?,
        val artistName: String?,
        val albumArtistName: String? = null,
        val albumTitle: String?,
        val embeddedPicture: ByteArray?,
    ) : MediaMetadata {
        override fun equals(other: Any?): Boolean = other is Audio &&
            fieldsWithoutEmbeddedPicture() == other.fieldsWithoutEmbeddedPicture() &&
            embeddedPicture.contentEquals(other.embeddedPicture)

        override fun hashCode(): Int =
            31 * fieldsWithoutEmbeddedPicture().hashCode() + embeddedPicture.contentHashCode()

        private fun fieldsWithoutEmbeddedPicture(): List<Any?> = listOf(
            durationUs,
            sampleRate,
            channelCount,
            bitRate,
            bitDepth,
            trackNumber,
            title,
            artistName,
            albumArtistName,
            albumTitle,
            mimeType,
            extension,
        )
    }

    @Serializable
    data class Image(
        override val mimeType: String,
        override val extension: String,
        val widthPx: Int,
        val heightPx: Int,
        val dateTimeOriginal: String?,
        val gpsLatitude: Double?,
        val gpsLongitude: Double?,
        val cameraMake: String?,
        val cameraModel: String?,
    ) : MediaMetadata
}
