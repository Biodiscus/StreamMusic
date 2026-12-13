package net.biodiscus.streammusic.core.streaming.device.airplay

import java.util.Locale

private const val SILENT_DECIBELS = -144f
private const val AUDIBLE_RANGE_DECIBELS = 30f
private const val TEXT_PARAMETERS_CONTENT_TYPE = "text/parameters"

/** AirPlay takes its volume in decibels: -144 is silence, -30 the quietest sound and 0 the loudest. */
internal fun airPlayVolumeDecibels(level: Float): Float {
    if (level <= 0f) return SILENT_DECIBELS
    return AUDIBLE_RANGE_DECIBELS * (level.coerceAtMost(1f) - 1f)
}

internal fun buildSetVolumeRequest(
    sessionUrl: String,
    level: Float,
    headers: Map<String, String> = emptyMap(),
): RtspRequest {
    val decibels = String.format(Locale.ROOT, "%.6f", airPlayVolumeDecibels(level))
    return RtspRequest(
        method = "SET_PARAMETER",
        url = sessionUrl,
        headers = headers + ("Content-Type" to TEXT_PARAMETERS_CONTENT_TYPE),
        body = "volume: $decibels\r\n".toByteArray(),
    )
}
