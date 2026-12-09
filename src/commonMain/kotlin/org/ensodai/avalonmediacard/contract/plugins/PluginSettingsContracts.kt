package org.ensodai.avalonmediacard.contract.plugins

import kotlinx.coroutines.flow.Flow
import kotlin.uuid.Uuid

enum class IntegrationSettingSource {
    PERSONAL,
    SHARED
}

data class ResolvedIntegrationSetting(
    val value: String,
    val source: IntegrationSettingSource
)

data class ResolvedSearchEngineSetting(
    val url: String,
    val apiKey: String,
    val source: IntegrationSettingSource
)

interface IntegrationSettingsManager {
    suspend fun getTmdbToken(userId: Uuid?): ResolvedIntegrationSetting?
    suspend fun getTorrServerHost(userId: Uuid?): ResolvedIntegrationSetting?
    suspend fun getTorrServerAuth(userId: Uuid?): String?
    suspend fun getTorrServerUseGst(userId: Uuid?): Boolean = false
    suspend fun getProwlarrSettings(userId: Uuid?): ResolvedSearchEngineSetting? = null
    suspend fun getJackettSettings(userId: Uuid?): ResolvedSearchEngineSetting? = null
    suspend fun hasTraktAuth(userId: Uuid?): Boolean = false
}

interface PluginSettings {
    suspend fun getString(key: String): String?
    suspend fun setString(key: String, value: String)
    suspend fun getBoolean(key: String, defaultValue: Boolean = false): Boolean
    suspend fun setBoolean(key: String, value: Boolean)
    fun observeString(key: String, defaultValue: String? = null): Flow<String?>
    fun observeBoolean(key: String, defaultValue: Boolean = false): Flow<Boolean>
}

interface UserPluginSettings {
    suspend fun getString(userId: Uuid, key: String): String?
    suspend fun setString(userId: Uuid, key: String, value: String)
    suspend fun getBoolean(userId: Uuid, key: String, defaultValue: Boolean = false): Boolean
    suspend fun setBoolean(userId: Uuid, key: String, value: Boolean)
    fun observeString(userId: Uuid, key: String, defaultValue: String? = null): Flow<String?>
    fun observeBoolean(userId: Uuid, key: String, defaultValue: Boolean = false): Flow<Boolean>
}
