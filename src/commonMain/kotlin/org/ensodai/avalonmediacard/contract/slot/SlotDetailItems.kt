package org.ensodai.avalonmediacard.contract.slot

import kotlinx.serialization.Serializable
import org.ensodai.avalonmediacard.contract.model.MediaKey
import org.ensodai.avalonmediacard.contract.model.NotificationType

@Serializable
data class GenreItem(
    val id: String,
    val name: String,
    val clickAction: Action? = null
)

@Serializable
enum class ValidationStatus {
    None,
    Pending,
    Success,
    Error
}

@Serializable
sealed interface SettingField {
    val key: String
    val label: String

    @Serializable
    data class Toggle(
        override val key: String,
        override val label: String,
        val value: Boolean,
        val onChangeAction: Action? = null
    ) : SettingField

    @Serializable
    data class TextField(
        override val key: String,
        override val label: String,
        val value: String,
        val placeholder: String? = null,
        val isSensitive: Boolean = false,
        val isEnabled: Boolean = true,
        val validateAction: Action? = null,
        val validationStatus: ValidationStatus = ValidationStatus.None,
        val validationMessage: String? = null
    ) : SettingField

    @Serializable
    data class Info(
        override val key: String,
        override val label: String,
        val description: String,
        val action: Action? = null,
        val actionLabel: String? = null
    ) : SettingField
}

@Serializable
data class SeasonItem(
    val id: String,
    val seasonNumber: Int,
    val name: String,
    val episodeCount: Int,
    val isFullyWatched: Boolean = false,
    val isWatching: Boolean = false,
    val selectAction: Action? = null,
    val markWatchedAction: Action? = null
)

@Serializable
data class SeasonContent(
    val isLoading: Boolean,
    val episodes: List<EpisodeItem>?
)

@Serializable
data class EpisodeItem(
    val id: String,
    val episodeNumber: Int,
    val name: String,
    val overview: String?,
    val stillUrl: String?,
    val airDate: String?,
    val voteAverage: Double?,
    val runtime: Int?,
    val isWatched: Boolean = false,
    val userRating: Int? = null,
    val playAction: Action? = null,
    val toggleWatchedAction: Action? = null
)

@Serializable
data class TorrentFileItem(
    val path: String,
    val size: Long,
    val isVideo: Boolean,
    val mappedSeasons: List<Int>?,
    val mappedEpisodes: List<Int>?,
    val fileIndex: Int? = null,
    val remapAction: Action? = null
)

@Serializable
data class NewEpisodeCardItem(
    val id: String,
    val mediaKey: MediaKey,
    val showTitle: String,
    val showPosterUrl: String? = null,
    val episodeTitle: String? = null,
    val seasonNumber: Int? = null,
    val episodeNumber: Int? = null,
    val airDate: String? = null,
    val durationMinutes: Int? = null,
    val stillUrl: String? = null,
    val overview: String? = null,
    val isNew: Boolean = false,
    val isWatched: Boolean = false,
    val voteAverage: Double? = null,
    val userRating: Int? = null,
    val playAction: Action? = null,
    val markWatchedAction: Action? = null,
    val openDetailsAction: Action? = null,
    val notificationType: NotificationType = NotificationType.EPISODE_RELEASE
)

@Serializable
data class MissedShowRollupItem(
    val mediaKey: MediaKey,
    val showTitle: String,
    val showPosterUrl: String? = null,
    val missedEpisodesCount: Int,
    val startSeason: Int,
    val startEpisode: Int,
    val endSeason: Int,
    val endEpisode: Int,
    val continueAction: Action? = null,
    val openDetailsAction: Action? = null
)

@Serializable
data class EpisodesSection(
    val sectionId: String,
    val title: String,
    val episodes: List<NewEpisodeCardItem> = emptyList()
)
