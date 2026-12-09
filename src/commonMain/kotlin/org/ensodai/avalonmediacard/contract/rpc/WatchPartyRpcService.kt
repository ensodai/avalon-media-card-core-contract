package org.ensodai.avalonmediacard.contract.rpc

import kotlinx.coroutines.flow.Flow
import kotlinx.rpc.annotations.Rpc
import org.ensodai.avalonmediacard.contract.common.WatchRoomId
import org.ensodai.avalonmediacard.contract.model.ClockSyncPing
import org.ensodai.avalonmediacard.contract.model.ClockSyncPong
import org.ensodai.avalonmediacard.contract.model.CreateRoomRequest
import org.ensodai.avalonmediacard.contract.model.JoinRoomResult
import org.ensodai.avalonmediacard.contract.model.LobbyEvent
import org.ensodai.avalonmediacard.contract.model.RoomPlaybackCommand
import org.ensodai.avalonmediacard.contract.model.SetLobbyStatusRequest
import org.ensodai.avalonmediacard.contract.model.UpdateRoomSourceRequest
import org.ensodai.avalonmediacard.contract.model.WatchRoomChatMessageDto
import org.ensodai.avalonmediacard.contract.model.WatchRoomDto
import org.ensodai.avalonmediacard.contract.model.WatchRoomEvent
import org.ensodai.avalonmediacard.contract.model.WatchRoomSummaryDto

@Rpc
interface WatchPartyRpcService {
    /**
     * Создает новую комнату совместного просмотра.
     */
    suspend fun createRoom(request: CreateRoomRequest): WatchRoomDto

    /**
     * Вход в комнату по временному PIN-коду (быстрый ввод с ТВ).
     */
    suspend fun joinRoomByPin(pin: String): JoinRoomResult

    /**
     * Вход в комнату по постоянному UUID (по ссылке или из списка сохраненных комнат).
     */
    suspend fun joinRoomById(roomId: WatchRoomId): JoinRoomResult

    /**
     * Возвращает список сохраненных активных комнат для конкретного тайтла.
     */
    suspend fun getSavedRoomsForMedia(mediaId: String): List<WatchRoomSummaryDto>

    /**
     * Реактивный поток сохраненных активных комнат для конкретного тайтла в реальном времени (WebSocket).
     */
    fun streamSavedRoomsForMedia(mediaId: String): Flow<List<WatchRoomSummaryDto>>

    /**
     * Возвращает список всех комнат пользователя (где он хост или участник).
     */
    suspend fun getUserRooms(): List<WatchRoomSummaryDto>

    /**
     * Реактивный поток актуального списка комнат пользователя в реальном времени (WebSocket).
     * Передает обновленный список при любых изменениях онлайна, фазы или состава комнат.
     */
    fun streamUserRooms(): Flow<List<WatchRoomSummaryDto>>

    /**
     * Покинуть комнату.
     */
    suspend fun leaveRoom(roomId: WatchRoomId): Boolean

    /**
     * Закрыть комнату (только для хоста).
     */
    suspend fun closeRoom(roomId: WatchRoomId): Boolean

    /**
     * Реактивный поток событий предстартового лобби (мультиплексируется поверх единого WebSocket-канала).
     */
    fun streamLobbyState(roomId: WatchRoomId): Flow<LobbyEvent>

    /**
     * Обновление готовности и намерения участника в лобби.
     */
    suspend fun setLobbyStatus(roomId: WatchRoomId, request: SetLobbyStatusRequest): Boolean

    /**
     * Смена медиа-источника комнаты (только для хоста).
     */
    suspend fun updateRoomSource(request: UpdateRoomSourceRequest): Boolean

    /**
     * Команда хоста на запуск совместного просмотра из лобби.
     */
    suspend fun triggerStartPlayback(roomId: WatchRoomId): Boolean

    /**
     * Реактивный поток событий комнаты в реальном времени (WebSocket).
     */
    fun streamRoomEvents(roomId: WatchRoomId): Flow<WatchRoomEvent>

    /**
     * Отправка команды управления воспроизведением (Play, Pause, Seek, ChangeEpisode).
     */
    suspend fun sendPlaybackCommand(roomId: WatchRoomId, command: RoomPlaybackCommand): Boolean

    /**
     * Отправка быстрой эмодзи-реакции поверх экрана.
     */
    suspend fun sendReaction(roomId: WatchRoomId, emoji: String): Boolean

    /**
     * Отправка текстового сообщения в чат совместного просмотра.
     */
    suspend fun sendChatMessage(roomId: WatchRoomId, text: String, playbackPositionMs: Long): Boolean

    /**
     * Получение истории сообщений для конкретной серии.
     */
    suspend fun getRoomChatHistory(roomId: WatchRoomId, season: Int?, episode: Int?): List<WatchRoomChatMessageDto>

    /**
     * SNTP синхронизация часов клиента и сервера.
     */
    suspend fun syncClock(ping: ClockSyncPing): ClockSyncPong
}
