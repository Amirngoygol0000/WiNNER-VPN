package com.winner.vpn

import java.nio.charset.StandardCharsets
import java.util.Base64
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class VlessUriParserTest {
    @Test
    fun parsesTlsWebSocketNode() {
        val node = VlessUriParser.parse(
            "vless://00000000-0000-4000-8000-000000000001@example.net:443?security=tls&sni=edge.example.net&type=ws&host=cdn.example.net&path=%2Fsocket%3Fed%3D2048#Sample"
        )
        assertNotNull(node)
        assertEquals("example.net", node!!.address)
        assertEquals(443, node.port)
        assertEquals("tls", node.security)
        assertEquals("ws", node.transport)
        assertEquals("edge.example.net", node.serverName)
        assertEquals("cdn.example.net", node.transportHost)
        assertEquals("/socket?ed=2048", node.transportPath)
        assertEquals("Sample", node.name)
    }

    @Test
    fun rejectsMalformedNode() {
        assertNull(VlessUriParser.parse("not-a-vless-link"))
        assertNull(VlessUriParser.parse("vless://missing-port@example.net"))
    }

    @Test
    fun decodesBase64SubscriptionWithoutLeakingEntries() {
        val source = "vless://00000000-0000-4000-8000-000000000001@example.net:443?security=tls&type=ws#A\n# comment\n"
        val encoded = Base64.getEncoder().encodeToString(source.toByteArray(StandardCharsets.UTF_8))
        val entries = SubscriptionDecoder.decode(encoded)
        assertEquals(1, entries.size)
        assertNotNull(VlessUriParser.parse(entries.single()))
    }
}
