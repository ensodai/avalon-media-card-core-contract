package org.ensodai.avalonmediacard.contract.plugins

import io.ktor.client.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.ensodai.avalonmediacard.contract.i18n.EmptyPluginI18n
import org.ensodai.avalonmediacard.contract.i18n.PluginI18n
import org.ensodai.avalonmediacard.contract.model.DynamicSection
import org.ensodai.avalonmediacard.contract.model.MediaCatalog
import org.ensodai.avalonmediacard.contract.model.UserSettingsDto
import kotlin.uuid.Uuid

/**
 * Контекст, предоставляемый плагину ядром при инициализации.
 */
class PluginContext(
    val pluginDir: String,
    val pluginName: String = "",
    val logger: PluginLogger,
    val httpClient: HttpClient,
    val catalog: MediaCatalog,
    val i18n: PluginI18n = EmptyPluginI18n,
    val userMovies: UserMovieProvider,
    val userCustomLists: UserCustomListProvider,
    val userEpisodes: UserEpisodeProvider,
    val sourceMappings: SourceMappingProvider = DefaultNoOpSourceMappingProvider,
    val torrentMappings: TorrentMappingProvider = DelegatingTorrentMappingProvider(sourceMappings),
    val settings: PluginSettings,
    val userSettings: UserPluginSettings,
    val integrationManager: IntegrationSettingsManager,
    val userMediaBindings: UserMediaBindingProvider,
    val updater: SlotUpdater = DummySlotUpdater,
    val slots: SlotRegistry = SlotRegistry(),
    val actions: ActionRegistry = ActionRegistry(),
    val streams: StreamRegistry = StreamRegistry(),
    val sidebars: SidebarRegistry = SidebarRegistry(),
    val recommendations: RecommendationEngineRegistrar,
    val telemetry: TelemetryProvider,
    val affinityStore: AffinityVectorStore,
    val genreDictionary: GenreDictionaryProvider,
    val feedCache: UserFeedCacheProvider = DefaultNoOpUserFeedCacheProvider,
    val userGlobalSettings: UserGlobalSettingsProvider = DefaultNoOpUserGlobalSettingsProvider,
    val episodeNotifications: UserEpisodeNotificationProvider = DummyUserEpisodeNotificationProvider,
    val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
)

private object DefaultNoOpSourceMappingProvider : SourceMappingProvider {
    override suspend fun getMappingsBySourceId(sourceId: String): List<SourceMapping> = emptyList()
    override suspend fun getMappingsByMediaId(mediaId: String): List<SourceMapping> = emptyList()
    override suspend fun getMappings(mediaId: String, sourceId: String): List<SourceMapping> = emptyList()
    override suspend fun saveMapping(mapping: SourceMapping): SourceMapping = mapping
    override suspend fun saveMappingsBatch(mappings: List<SourceMapping>) {}
    override suspend fun clearMappingsByMediaId(mediaId: String) {}
    override suspend fun clearMappingsBySourceId(sourceId: String) {}
}

private class DelegatingTorrentMappingProvider(
    private val sourceMappings: SourceMappingProvider
) : TorrentMappingProvider {
    override suspend fun getMappingsByHash(torrentHash: String): List<TorrentMapping> =
        sourceMappings.getMappingsBySourceId(torrentHash).map { it.toTorrentMapping() }

    override suspend fun getMappingsByMediaId(mediaId: String): List<TorrentMapping> =
        sourceMappings.getMappingsByMediaId(mediaId).map { it.toTorrentMapping() }

    override suspend fun saveMapping(
        torrentHash: String,
        filePath: String,
        seasons: List<Int>?,
        episodes: List<Int>?,
        isAbsolute: Boolean,
        isManual: Boolean,
        mediaId: String?,
        fileIndex: Int?,
        fileSize: Long?
    ): TorrentMapping {
        val saved = sourceMappings.saveMapping(
            SourceMapping(
                sourceType = "torrserver",
                sourceId = torrentHash,
                itemKey = filePath,
                seasons = seasons,
                episodes = episodes,
                isAbsolute = isAbsolute,
                isManual = isManual,
                mediaId = mediaId,
                fileIndex = fileIndex,
                fileSize = fileSize
            )
        )
        return saved.toTorrentMapping()
    }

    override suspend fun clearMappingsByMediaId(mediaId: String) =
        sourceMappings.clearMappingsByMediaId(mediaId)
}

private object DefaultNoOpUserFeedCacheProvider : UserFeedCacheProvider {
    override suspend fun getSections(userId: Uuid, scope: String, language: String): List<DynamicSection>? = null
    override suspend fun saveSections(userId: Uuid, scope: String, language: String, sections: List<DynamicSection>) {}
    override suspend fun invalidateUser(userId: Uuid) {}
    override suspend fun invalidateAll() {}
}

private object DefaultNoOpUserGlobalSettingsProvider : UserGlobalSettingsProvider {
    override suspend fun getUserSettings(userId: Uuid): UserSettingsDto? = null
}
