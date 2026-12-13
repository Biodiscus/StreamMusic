package net.biodiscus.streammusic.core.devicevolume

import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import net.biodiscus.streammusic.testing.FakeDeviceVolumeRepository
import org.junit.Assert.assertEquals
import org.junit.Test

class DeviceVolumeRepositoryTest {

    private val repository = FakeDeviceVolumeRepository()

    @Test
    fun `a device that was never set emits nothing`() = runTest {
        repository.setLevel("10.0.0.3", 0.9f)

        repository.observeLevel("10.0.0.2").test {
            expectNoEvents()
        }
    }

    @Test
    fun `a level that was set before is emitted at once`() = runTest {
        repository.setLevel("10.0.0.2", 0.4f)

        repository.observeLevel("10.0.0.2").test {
            assertEquals(0.4f, awaitItem())
        }
    }

    @Test
    fun `a new level of the device is emitted`() = runTest {
        repository.observeLevel("10.0.0.2").test {
            repository.setLevel("10.0.0.2", 0.7f)

            assertEquals(0.7f, awaitItem())
        }
    }
}
