package net.biodiscus.streammusic.core.devicevolume

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map

/**
 * The volume the user set per device, from 0.0 (silent) to 1.0 (loudest), remembered across sessions.
 * A device without a level was never set, so the app leaves its own volume alone.
 */
interface DeviceVolumeRepository {
    /** The level per device host. */
    val levels: StateFlow<Map<String, Float>>

    fun setLevel(host: String, level: Float)

    /** Forgets every level. */
    fun clear()
}

/** Emits the level of one device now (if it was ever set) and each time it changes. */
internal fun DeviceVolumeRepository.observeLevel(host: String): Flow<Float> =
    levels.map { levelByHost -> levelByHost[host] }.filterNotNull()
