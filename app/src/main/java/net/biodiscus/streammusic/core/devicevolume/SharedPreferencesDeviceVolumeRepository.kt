package net.biodiscus.streammusic.core.devicevolume

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private const val PREFERENCES_FILE_NAME = "device_volumes"
private const val LEVELS_KEY = "levels"

@Singleton
internal class SharedPreferencesDeviceVolumeRepository @Inject constructor(
    @ApplicationContext context: Context,
) : DeviceVolumeRepository {

    private val preferences: SharedPreferences =
        context.getSharedPreferences(PREFERENCES_FILE_NAME, Context.MODE_PRIVATE)

    private val mutableLevels = MutableStateFlow(decodeDeviceVolumes(preferences.getString(LEVELS_KEY, null)))

    override val levels: StateFlow<Map<String, Float>> = mutableLevels.asStateFlow()

    override fun setLevel(host: String, level: Float) {
        mutableLevels.update { levels -> levels + (host to level) }
        save()
    }

    override fun clear() {
        mutableLevels.value = emptyMap()
        save()
    }

    private fun save() {
        preferences.edit().putString(LEVELS_KEY, encodeDeviceVolumes(mutableLevels.value)).apply()
    }
}
