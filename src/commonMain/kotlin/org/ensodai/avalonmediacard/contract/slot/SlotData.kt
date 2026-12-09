package org.ensodai.avalonmediacard.contract.slot

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.ensodai.avalonmediacard.contract.model.ClickstreamContext
import org.ensodai.avalonmediacard.contract.model.MediaKey
import org.ensodai.avalonmediacard.contract.model.MediaStatus
import org.ensodai.avalonmediacard.contract.plugins.MediaStream

@Serializable
sealed interface SlotData {

    @Serializable 
    data class Header(
        val title: String,
        val originalTitle: String? = null,
        val subtitle: String? = null,
        val tagline: String? = null,
        val rating: Double? = null,
        val ratings: List<MediaRatingItem> = emptyList(),
        val genres: List<GenreItem> = emptyList(),
        val releaseDate: String? = null,
        val posterUrl: String? = null,
        val backgroundUrl: String? = null,
        val directorName: String? = null,
        val directorId: String? = null,
        val directorImageUrl: String? = null,
        val trailerUrl: String? = null,
        val mediaType: String? = null,
        val status: String? = null,
        val productionCountries: List<String> = emptyList()
    ) : SlotData

    @Serializable 
    data class ButtonGroup(val buttons: List<ButtonItem>) : SlotData

    @Serializable 
    data class Text(val content: String) : SlotData

    @Serializable 
    data class Cast(val title: String, val members: List<CastMemberItem>) : SlotData

    @Serializable 
    data class Carousel(
        val id: String, 
        val title: String, 
        val items: List<MovieCarouselItem>,
        val loadMoreAction: Action? = null,
        val titleAction: Action? = null,
        val telemetryContext: ClickstreamContext? = null
    ) : SlotData

    @Serializable
    data class Hero(
        val id: String,
        val title: String,
        val subtitle: String? = null,
        val items: List<MovieCarouselItem>,
        val telemetryContext: ClickstreamContext? = null
    ) : SlotData

    @Serializable
    data class CarouselBackdrops(
        val id: String,
        val title: String,
        val items: List<MovieCarouselItem>,
        val loadMoreAction: Action? = null,
        val titleAction: Action? = null,
        val telemetryContext: ClickstreamContext? = null
    ) : SlotData

    @Serializable
    data class Exploration(
        val id: String,
        val title: String,
        val items: List<MovieCarouselItem>,
        val loadMoreAction: Action? = null,
        val telemetryContext: ClickstreamContext? = null
    ) : SlotData

    @Serializable
    data class Banner(
        val id: String,
        val title: String,
        val description: String,
        val iconName: String? = null,
        val primaryAction: Action? = null,
        val primaryActionLabel: String? = null
    ) : SlotData

    @Serializable 
    data class Comments(
        val title: String, 
        val comments: List<CommentItem>,
        val loadMoreAction: Action? = null,
        val currentPage: Int = 1
    ) : SlotData
    
    @Serializable
    data class ContinueWatching(
        val mediaId: String,
        val title: String,
        val subtitle: String? = null,
        val progressPercent: Float? = null,
        val playAction: Action? = null
    ) : SlotData
    
    @Serializable
    data class UserActions(
        val mediaKey: MediaKey,
        val currentStatus: MediaStatus,
        val currentRating: Int?,
        val maxRating: Int = 10,
        val statusOptions: Map<MediaStatus, Action> = emptyMap(),
        val ratingOptions: Map<Int, Action> = emptyMap()
    ) : SlotData
    
    @Serializable
    data class SyncStatus(
        val statusText: String,
        val isSyncing: Boolean,
        val lastSyncText: String? = null
    ) : SlotData

    @Serializable
    data class Grid(
        val id: String,
        val title: String? = null,
        val items: List<MovieCarouselItem>,
        val loadMoreAction: Action? = null,
        val telemetryContext: ClickstreamContext? = null
    ) : SlotData

    @Serializable
    data class TvSeasons(
        val seasons: List<SeasonItem>,
        val selectedSeasonNumber: Int,
        val seasonContents: Map<Int, SeasonContent>
    ) : SlotData

    @Serializable
    data class SettingsGroup(
        val title: String,
        val description: String? = null,
        val fields: List<SettingField>,
        val saveAction: Action? = null,
        val saveActionLabel: String? = null,
        val isSaveEnabled: Boolean = true,
        val connectionStatus: ValidationStatus = ValidationStatus.None
    ) : SlotData

    @Serializable
    data class SourceSubFilter(
        val id: String,
        val label: String,
        val count: Int? = null
    )

    @Serializable
    data class MediaSources(
        val sources: List<MediaStream>,
        val mediaKey: MediaKey? = null,
        val providerId: String? = null,
        val providerTitle: String? = null,
        val subFilters: List<SourceSubFilter> = emptyList()
    ) : SlotData

    @Serializable
    data class TorrentInspector(
        val torrentHash: String,
        val torrentTitle: String,
        val files: List<TorrentFileItem>
    ) : SlotData

    @Serializable
    data class EpisodesFeed(
        val sections: List<EpisodesSection> = emptyList(),
        val rollups: List<MissedShowRollupItem> = emptyList(),
        val totalUnreadCount: Int = 0,
        val recentUnreadCount: Int = 0,
        val unwatchedCount: Int = 0,
        val markAllReadAction: Action? = null
    ) : SlotData

    @Serializable
    @SerialName("v1.unsupported")
    data class Unsupported(val rawKind: String? = null) : SlotData
}
