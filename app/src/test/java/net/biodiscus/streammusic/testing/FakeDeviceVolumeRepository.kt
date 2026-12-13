package net.biodiscus.streammusic.testing

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import net.biodiscus.streammusic.core.devicevolume.DeviceVolumeRepository

class FakeDeviceVolumeRepository(initialLevels: Map<String, Float> = emptyMap()) : DeviceVolumeRepository {

    private val mutableLevels = MutableStateFlow(initialLevels)

    override val levels: StateFlow<Map<String, Float>> = mutableLevels.asStateFlow()

    override fun setLevel(host: String, level: Float) {
        mutableLevels.value = mutableLevels.value + (host to level)
    }

    override fun clear() {
        mutableLevels.value = emptyMap()
    }
}
