package org.ensodai.avalonmediacard.contract.rpc

import kotlinx.rpc.annotations.Rpc
import org.ensodai.avalonmediacard.contract.admin.AdminActionResponse
import org.ensodai.avalonmediacard.contract.admin.CreateUserRequest
import org.ensodai.avalonmediacard.contract.admin.GlobalIntegrationSettingsDto
import org.ensodai.avalonmediacard.contract.admin.PluginProxySettingDto
import org.ensodai.avalonmediacard.contract.admin.ServerSystemInfoDto
import org.ensodai.avalonmediacard.contract.admin.TestPluginProxyRequest
import org.ensodai.avalonmediacard.contract.admin.TestTmdbProxyRequest
import org.ensodai.avalonmediacard.contract.admin.TmdbConnectionOutcome
import org.ensodai.avalonmediacard.contract.admin.TmdbProxySettingDto
import org.ensodai.avalonmediacard.contract.admin.UpdateGlobalIntegrationSettingsRequest
import org.ensodai.avalonmediacard.contract.admin.UpdateJackettSettingsRequest
import org.ensodai.avalonmediacard.contract.admin.UpdatePluginProxyRequest
import org.ensodai.avalonmediacard.contract.admin.UpdateProwlarrSettingsRequest
import org.ensodai.avalonmediacard.contract.admin.UpdateTmdbProxyRequest
import org.ensodai.avalonmediacard.contract.admin.UpdateTmdbSettingsRequest
import org.ensodai.avalonmediacard.contract.admin.UpdateTorrServerSettingsRequest
import org.ensodai.avalonmediacard.contract.admin.UserDto
import org.ensodai.avalonmediacard.contract.common.UserId
import org.ensodai.avalonmediacard.contract.model.UserRole
import org.ensodai.avalonmediacard.contract.model.UserStatus

@Rpc
interface AdminRpcService {
    suspend fun uploadPlugin(fileName: String, fileContent: ByteArray): Boolean
    suspend fun createUser(request: CreateUserRequest): AdminActionResponse
    suspend fun getUsers(): List<UserDto>
    suspend fun updateUserStatus(userId: UserId, status: UserStatus): AdminActionResponse
    suspend fun updateUserRole(userId: UserId, role: UserRole): AdminActionResponse
    suspend fun resetUserPassword(userId: UserId, newPasswordRaw: String): AdminActionResponse
    suspend fun deleteUser(userId: UserId): AdminActionResponse
    
    suspend fun getGlobalIntegrationSettings(): GlobalIntegrationSettingsDto
    suspend fun updateGlobalIntegrationSettings(request: UpdateGlobalIntegrationSettingsRequest): AdminActionResponse
    suspend fun updateTmdbSettings(request: UpdateTmdbSettingsRequest): AdminActionResponse
    suspend fun updateTorrServerSettings(request: UpdateTorrServerSettingsRequest): AdminActionResponse
    suspend fun updateProwlarrSettings(request: UpdateProwlarrSettingsRequest): AdminActionResponse
    suspend fun updateJackettSettings(request: UpdateJackettSettingsRequest): AdminActionResponse
    suspend fun testTmdbConnection(token: String): AdminActionResponse
    suspend fun diagnoseTmdbConnection(token: String): TmdbConnectionOutcome
    suspend fun testTorrServerConnection(host: String, login: String?, password: String?): AdminActionResponse
    suspend fun testProwlarrConnection(url: String, apiKey: String): AdminActionResponse
    suspend fun testJackettConnection(url: String, apiKey: String): AdminActionResponse

    suspend fun getPluginProxySettings(): List<PluginProxySettingDto>
    suspend fun updatePluginProxySetting(request: UpdatePluginProxyRequest): AdminActionResponse
    suspend fun testPluginProxy(request: TestPluginProxyRequest): AdminActionResponse

    suspend fun getTmdbProxySetting(): TmdbProxySettingDto
    suspend fun updateTmdbProxySetting(request: UpdateTmdbProxyRequest): AdminActionResponse
    suspend fun testTmdbProxy(request: TestTmdbProxyRequest): AdminActionResponse

    suspend fun getSystemInfo(): ServerSystemInfoDto
    suspend fun clearDiscoverCache(): AdminActionResponse
    suspend fun clearFeedCache(): AdminActionResponse
    suspend fun clearMediaCache(): AdminActionResponse
    suspend fun reloadPlugins(): AdminActionResponse
}
