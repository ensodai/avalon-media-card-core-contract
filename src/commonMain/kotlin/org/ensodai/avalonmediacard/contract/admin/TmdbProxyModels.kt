package org.ensodai.avalonmediacard.contract.admin

import kotlinx.serialization.Serializable

private const val DEFAULT_TMDB_PROXY_PORT = 8080

@Serializable
data class TmdbProxySettingDto(
    val isEnabled: Boolean = false,
    val type: ProxyType = ProxyType.HTTP,
    val host: String = "",
    val port: Int = DEFAULT_TMDB_PROXY_PORT,
    val username: String? = null,
    val password: String? = null,
    val proxyApi: Boolean = true,
    val proxyImages: Boolean = true
)

@Serializable
data class UpdateTmdbProxyRequest(
    val isEnabled: Boolean,
    val type: ProxyType = ProxyType.HTTP,
    val host: String,
    val port: Int,
    val username: String? = null,
    val password: String? = null,
    val proxyApi: Boolean = true,
    val proxyImages: Boolean = true
)

@Serializable
data class TestTmdbProxyRequest(
    val type: ProxyType = ProxyType.HTTP,
    val host: String,
    val port: Int,
    val username: String? = null,
    val password: String? = null,
    val proxyApi: Boolean = true,
    val proxyImages: Boolean = true
)
