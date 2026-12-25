package org.ensodai.avalonmediacard.contract.slot

import kotlinx.serialization.Polymorphic
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

import org.ensodai.avalonmediacard.contract.model.MediaKey
import org.ensodai.avalonmediacard.contract.ui.navigation.Screen
import org.ensodai.avalonmediacard.contract.plugins.AudioTrack
import org.ensodai.avalonmediacard.contract.plugins.MediaStream
import org.ensodai.avalonmediacard.contract.plugins.SubtitleTrack
import kotlin.uuid.Uuid

@Polymorphic
interface Action

// --- Local Actions (Сайд-эффекты на клиенте) ---
sealed interface LocalAction : Action

@Serializable 
data class ActionNavigate(val screen: Screen) : LocalAction

@Serializable 
data class ActionPlayVideo(
    val url: String,
    val title: String,
    val streamId: String? = null,
    val durationSeconds: Double? = null,
    val startPositionSeconds: Long? = null,
    val playlist: List<MediaStream> = emptyList(),
    val mediaKey: MediaKey? = null,
    val audioTracks: List<AudioTrack> = emptyList(),
    val subtitleTracks: List<SubtitleTrack> = emptyList(),
    val audioTrackIndex: Int? = null
) : LocalAction

@Serializable 
data class ActionPreparePlayer(
    val key: MediaKey,
    val title: String,
    val playlist: List<MediaStream> = emptyList(),
    val targetSeason: Int? = null,
    val targetEpisode: Int? = null
) : LocalAction

@Serializable 
data class ActionOpenUrl(val url: String) : LocalAction

@Serializable
data class ActionOpenSources(val key: MediaKey) : LocalAction



// --- Server Actions (RPC команды на сервер) ---
// Открытый интерфейс для полиморфизма (плагины будут добавлять свои экшены)
@Polymorphic
interface ServerAction : Action

interface TemplateAction : ServerAction {
    fun withParameter(key: String, value: Any): TemplateAction
}

fun Action.withParameter(key: String, value: Any): Action {
    return if (this is TemplateAction) this.withParameter(key, value) else this
}

interface UserAwareCommand {
    var userId: Uuid?
}

@Serializable
data class SaveEpisodeProgressCommand(
    val mediaId: String,
    val season: Int,
    val episode: Int,
    val progressSeconds: Long,
    val durationSeconds: Long,
    val isWatched: Boolean
) : ServerAction

@Serializable
data class SaveMovieProgressCommand(
    val mediaId: String,
    val progressSeconds: Long,
    val durationSeconds: Long,
    val isWatched: Boolean
) : ServerAction

@Serializable
data class ToggleEpisodeWatchedCommand(
    val key: MediaKey,
    val seasonNumber: Int,
    val episodeNumber: Int,
    val isWatched: Boolean
) : ServerAction

@Serializable
data class RateEpisodeCommand(
    val key: MediaKey,
    val seasonNumber: Int,
    val episodeNumber: Int,
    val rating: Int
) : ServerAction


@Serializable
data class SearchQueryCommand(val query: String) : ServerAction

@Serializable
data class UpdateIntegrationSettingCommand(
    val integrationId: String,
    val key: String,
    val value: String = ""
) : TemplateAction {
    override fun withParameter(key: String, value: Any): TemplateAction {
        return when (key) {
            "key" -> copy(key = value.toString())
            "value" -> copy(value = value.toString())
            else -> this
        }
    }
}


@Serializable
data class RefreshIntegrationsCommand(val service: String) : ServerAction

@Serializable
data class UploadCustomTorrentCommand(
    val key: MediaKey,
    val fileName: String,
    val fileBytes: ByteArray
) : ServerAction

@Serializable
data class ToggleCollectionCommand(
    val key: MediaKey,
    val inCollection: Boolean
) : ServerAction

@Serializable
data class SetRatingCommand(
    val key: MediaKey,
    val rating: Int
) : ServerAction

@Serializable
data class SetStatusCommand(
    val key: MediaKey,
    val status: org.ensodai.avalonmediacard.contract.model.MediaStatus
) : ServerAction

@Serializable
data class ToggleCustomListCommand(
    val key: MediaKey,
    val listId: String
) : ServerAction

@Serializable
data class CreateCustomListCommand(
    val key: MediaKey,
    val listName: String
) : TemplateAction {
    override fun withParameter(key: String, value: Any): TemplateAction {
        return when (key) {
            "listName" -> copy(listName = value.toString())
            else -> this
        }
    }
}

@Serializable
data class UpdateCustomListCommand(
    val listId: Uuid,
    val name: String,
    val iconName: String? = null
) : ServerAction

@Serializable
data class MarkSeasonWatchedCommand(
    val key: MediaKey,
    val seasonNumber: Int,
    val isWatched: Boolean
) : ServerAction

@Serializable
data class SelectSeasonCommand(
    val key: MediaKey,
    val seasonNumber: Int
) : ServerAction

@Serializable
data object MarkNotificationsReadCommand : ServerAction
