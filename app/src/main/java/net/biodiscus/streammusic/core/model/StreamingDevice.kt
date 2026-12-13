package net.biodiscus.streammusic.core.model

/**
 * A speaker, TV or other receiver found on the local network.
 *
 * [host] is always an IPv4 address, because stream URLs and control URLs are built from it.
 */
data class StreamingDevice(
    val name: String,
    val protocol: DeviceProtocol,
    val host: String,
    val port: Int,
    val avTransportControlUrl: String? = null,
    val renderingControlUrl: String? = null,
    val raop: RaopServiceInfo? = null,
) {
    val id: String = "${protocol.name}@$host"

    val canReceiveStream: Boolean = protocol.isImplemented && (raop?.canReceiveAudioWith(protocol) ?: true)

    /** AriaCast has no volume command, and a UPnP device needs a RenderingControl service to take one. */
    val canSetVolume: Boolean = when (protocol) {
        DeviceProtocol.SONOS,
        DeviceProtocol.HEOS,
        DeviceProtocol.SAMSUNG_MULTIROOM,
        DeviceProtocol.DLNA,
        -> renderingControlUrl != null
        DeviceProtocol.CHROMECAST,
        DeviceProtocol.AIRPLAY,
        DeviceProtocol.AIRPLAY_2,
        -> true
        DeviceProtocol.ARIACAST,
        DeviceProtocol.FIRE_TV,
        DeviceProtocol.SPOTIFY_CONNECT,
        DeviceProtocol.BOSE_SOUNDTOUCH,
        -> false
    }
}
