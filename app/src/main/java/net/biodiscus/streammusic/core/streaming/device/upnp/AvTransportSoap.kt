package net.biodiscus.streammusic.core.streaming.device.upnp

internal const val AV_TRANSPORT_SERVICE = "urn:schemas-upnp-org:service:AVTransport:1"
internal const val RENDERING_CONTROL_SERVICE = "urn:schemas-upnp-org:service:RenderingControl:1"

/** The value of the SOAPACTION header for an action of [service]. The quotes are part of the value. */
internal fun soapActionHeader(action: String, service: String = AV_TRANSPORT_SERVICE): String = "\"$service#$action\""

internal fun buildSoapRequestBody(
    action: String,
    arguments: List<Pair<String, String>>,
    service: String = AV_TRANSPORT_SERVICE,
): String {
    val argumentsXml = arguments.joinToString("") { (name, value) -> "<$name>${escapeXml(value)}</$name>" }
    return """<?xml version="1.0" encoding="utf-8"?>""" +
        """<s:Envelope xmlns:s="http://schemas.xmlsoap.org/soap/envelope/" """ +
        """s:encodingStyle="http://schemas.xmlsoap.org/soap/encoding/">""" +
        "<s:Body>" +
        """<u:$action xmlns:u="$service">""" +
        "<InstanceID>0</InstanceID>" +
        argumentsXml +
        "</u:$action>" +
        "</s:Body>" +
        "</s:Envelope>"
}

private fun escapeXml(text: String): String =
    text.replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
