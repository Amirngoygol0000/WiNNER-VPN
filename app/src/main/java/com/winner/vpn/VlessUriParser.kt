package com.winner.vpn

import java.net.URI
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.util.Base64

data class VlessNode(
    val id: String,
    val address: String,
    val port: Int,
    val name: String,
    val security: String,
    val transport: String,
    val serverName: String?,
    val transportHost: String?,
    val transportPath: String?
)

object SubscriptionDecoder {
    fun decode(raw: String): List<String> {
        val clean = raw.trim().removePrefix("\uFEFF")
        if (clean.isEmpty()) return emptyList()

        fun entries(text: String): List<String> = text.lineSequence()
            .map { it.trim() }
            .filter { it.startsWith("vless://", ignoreCase = true) }
            .distinct()
            .toList()

        val direct = entries(clean)
        if (direct.isNotEmpty()) return direct

        val decoded = runCatching {
            String(Base64.getMimeDecoder().decode(clean), StandardCharsets.UTF_8)
        }.getOrNull() ?: return emptyList()

        return entries(decoded)
    }
}

object VlessUriParser {
    fun parse(value: String): VlessNode? = runCatching {
        val uri = URI(value.trim())
        require(uri.scheme.equals("vless", ignoreCase = true))

        val id = uri.rawUserInfo?.substringBefore(':')?.takeIf { it.isNotBlank() }
            ?: throw IllegalArgumentException("Missing VLESS identity")
        val address = uri.host?.takeIf { it.isNotBlank() }
            ?: throw IllegalArgumentException("Missing server address")
        val port = uri.port
        require(port in 1..65535) { "Invalid server port" }

        val query = uri.rawQuery.orEmpty().split('&')
            .filter { it.isNotBlank() }
            .associate { item ->
                val pair = item.split('=', limit = 2)
                decodePart(pair[0]) to decodePart(pair.getOrElse(1) { "" })
            }

        val name = uri.rawFragment?.let(::decodePart)?.takeIf { it.isNotBlank() } ?: address
        VlessNode(
            id = id,
            address = address,
            port = port,
            name = name,
            security = query["security"] ?: "none",
            transport = query["type"] ?: "tcp",
            serverName = query["sni"] ?: query["servername"],
            transportHost = query["host"],
            transportPath = query["path"]
        )
    }.getOrNull()

    private fun decodePart(value: String): String =
        URLDecoder.decode(value, StandardCharsets.UTF_8.name())
}
