package net.biodiscus.streammusic.core.devicevolume.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import net.biodiscus.streammusic.core.devicevolume.DeviceVolumeRepository
import net.biodiscus.streammusic.core.devicevolume.SharedPreferencesDeviceVolumeRepository

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DeviceVolumeModule {

    @Binds
    abstract fun bindDeviceVolumeRepository(repository: SharedPreferencesDeviceVolumeRepository): DeviceVolumeRepository
}
