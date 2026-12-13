package net.biodiscus.streammusic.core.devicevolume

import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

internal fun encodeDeviceVolumes(levels: Map<String, Float>): String = Json.encodeToString(levels)

/** Saved levels that cannot be read count as no levels. */
internal fun decodeDeviceVolumes(text: String?): Map<String, Float> {
    if (text == null) return emptyMap()
    return try {
        Json.decodeFromString<Map<String, Float>>(text)
    } catch (_: SerializationException) {
        emptyMap()
    }
}
