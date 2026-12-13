package net.biodiscus.streammusic.core.devicevolume

import org.junit.Assert.assertEquals
import org.junit.Test

class DeviceVolumesJsonTest {

    @Test
    fun `saved levels are read back unchanged`() {
        val levels = mapOf("10.0.0.2" to 0.25f, "10.0.0.3" to 1f)

        assertEquals(levels, decodeDeviceVolumes(encodeDeviceVolumes(levels)))
    }

    @Test
    fun `nothing saved means no levels`() {
        assertEquals(emptyMap<String, Float>(), decodeDeviceVolumes(null))
    }

    @Test
    fun `text that cannot be read means no levels`() {
        assertEquals(emptyMap<String, Float>(), decodeDeviceVolumes("""{"10.0.0.2":"loud"}"""))
    }
}
