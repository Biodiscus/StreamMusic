package net.biodiscus.streammusic.core.streaming.device.airplay

import org.junit.Assert.assertEquals
import org.junit.Test

class AirPlayVolumeTest {

    @Test
    fun `the loudest level is 0 decibels`() {
        assertEquals(0f, airPlayVolumeDecibels(1f), 0.001f)
    }

    @Test
    fun `half the level is half way between the quietest sound and the loudest`() {
        assertEquals(-15f, airPlayVolumeDecibels(0.5f), 0.001f)
    }

    @Test
    fun `the lowest level is silence`() {
        assertEquals(-144f, airPlayVolumeDecibels(0f), 0.001f)
    }

    @Test
    fun `a level above the loudest is the loudest`() {
        assertEquals(0f, airPlayVolumeDecibels(1.5f), 0.001f)
    }

    @Test
    fun `the volume request is a text parameter with the decibels`() {
        val request = buildSetVolumeRequest("rtsp://10.0.0.5/1", level = 0.5f)

        assertEquals("SET_PARAMETER", request.method)
        assertEquals("text/parameters", request.headers["Content-Type"])
        assertEquals("volume: -15.000000\r\n", String(request.body ?: ByteArray(0)))
    }
}
