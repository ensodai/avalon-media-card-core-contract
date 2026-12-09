package org.ensodai.avalonmediacard.contract.model

import kotlinx.serialization.Serializable
import org.ensodai.avalonmediacard.contract.common.UserId
import org.ensodai.avalonmediacard.contract.common.WatchRoomId
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * Модель текстового сообщения чата в комнате совместного просмотра.
 */
@Serializable
data class WatchRoomChatMessageDto(
    val id: Uuid,
    val roomId: WatchRoomId,
    val senderUserId: UserId,
    val senderUsername: String,
    val senderAvatarUrl: String? = null,
    val text: String,
    val playbackPositionMs: Long,
    val season: Int? = null,
    val episode: Int? = null,
    val createdAt: Instant
)
