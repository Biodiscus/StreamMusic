package net.biodiscus.streammusic.core.streaming.device.upnp

import kotlinx.coroutines.CoroutineStart
import java.io.IOException
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import net.biodiscus.streammusic.core.model.DeviceProtocol
import net.biodiscus.streammusic.core.streaming.device.SessionAudio
import net.biodiscus.streammusic.testing.FakeHttpAudioStream
import net.biodiscus.streammusic.testing.aDevice
import org.junit.Assert.assertEquals
import org.junit.Test

class UpnpDeviceStreamerTest {

    private val client = RecordingAvTransportClient()
    private val device = aDevice(protocol = DeviceProtocol.DLNA, host = "127.0.0.1")
    private val audio = SessionAudio(pcmFrames = emptyFlow(), httpStream = FakeHttpAudioStream(port = 40_000))

    @Test
    fun `sets the stream address and then plays`() = runTest {
        val job = launch(start = CoroutineStart.UNDISPATCHED) { streamer().stream {} }

        assertEquals(
            listOf("setUri http://127.0.0.1/control http://127.0.0.1:40000/stream.aac", "play http://127.0.0.1/control"),
            client.calls,
        )
        job.cancel()
    }

    @Test
    fun `reports streaming after play succeeded`() = runTest {
        var streaming = false

        val job = launch(start = CoroutineStart.UNDISPATCHED) { streamer().stream { streaming = true } }

        assertEquals(true, streaming)
        job.cancel()
    }

    @Test
    fun `stops the device when cancelled`() = runTest {
        val job = launch(start = CoroutineStart.UNDISPATCHED) { streamer().stream {} }

        job.cancel()
        job.join()

        assertEquals("stop http://127.0.0.1/control", client.calls.last())
    }

    @Test
    fun `Sonos gets a radio scheme address`() = runTest {
        val sonos = aDevice(protocol = DeviceProtocol.SONOS, host = "127.0.0.1")

        val job = launch(start = CoroutineStart.UNDISPATCHED) {
            UpnpDeviceStreamer(sonos, audio, client).stream {}
        }

        assertEquals(
            "setUri http://127.0.0.1/control x-rincon-mp3radio://127.0.0.1:40000/stream.aac",
            client.calls.first(),
        )
        job.cancel()
    }

    @Test
    fun `sets the volume of the renderer after it plays`() = runTest {
        val job = launch(start = CoroutineStart.UNDISPATCHED) {
            UpnpDeviceStreamer(device, audio, client, flowOf(0.4f)).stream {}
        }

        assertEquals("setVolume http://127.0.0.1/rendering 40", client.calls.last())
        job.cancel()
    }

    @Test
    fun `keeps streaming when the renderer refuses the volume`() = runTest {
        client.refusesVolume = true
        var streaming = false

        val job = launch(start = CoroutineStart.UNDISPATCHED) {
            UpnpDeviceStreamer(device, audio, client, flowOf(0.4f)).stream { streaming = true }
        }

        assertEquals(true, streaming)
        assertEquals(true, job.isActive)
        job.cancel()
    }

    @Test
    fun `does not set the volume of a renderer without a rendering control`() = runTest {
        val withoutRendering = device.copy(renderingControlUrl = null)

        val job = launch(start = CoroutineStart.UNDISPATCHED) {
            UpnpDeviceStreamer(withoutRendering, audio, client, flowOf(0.4f)).stream {}
        }

        assertEquals(listOf("setUri", "play"), client.calls.map { call -> call.substringBefore(" ") })
        job.cancel()
    }

    @Test
    fun `leaves the volume of the renderer alone when none was set`() = runTest {
        val job = launch(start = CoroutineStart.UNDISPATCHED) { streamer().stream {} }

        assertEquals(listOf("setUri", "play"), client.calls.map { call -> call.substringBefore(" ") })
        job.cancel()
    }

    @Test
    fun `volume percent rounds the level to a whole number`() {
        assertEquals(33, volumePercentOf(0.333f))
    }

    @Test
    fun `volume percent stays between 0 and 100`() {
        assertEquals(listOf(0, 100), listOf(volumePercentOf(-1f), volumePercentOf(2f)))
    }

    private fun streamer() = UpnpDeviceStreamer(device, audio, client)
}

private class RecordingAvTransportClient : AvTransportClient {
    val calls = mutableListOf<String>()

    override suspend fun setAvTransportUri(controlUrl: String, mediaUrl: String) {
        calls.add("setUri $controlUrl $mediaUrl")
    }

    override suspend fun play(controlUrl: String) {
        calls.add("play $controlUrl")
    }

    override suspend fun stop(controlUrl: String) {
        calls.add("stop $controlUrl")
    }

    var refusesVolume = false

    override suspend fun setVolume(renderingControlUrl: String, volumePercent: Int) {
        calls.add("setVolume $renderingControlUrl $volumePercent")
        if (refusesVolume) throw IOException("refused")
    }
}
