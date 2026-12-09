package org.ensodai.avalonmediacard.contract.plugins

import kotlinx.coroutines.flow.Flow
import org.ensodai.avalonmediacard.contract.model.MediaKey
import org.ensodai.avalonmediacard.contract.model.SidebarItem
import org.ensodai.avalonmediacard.contract.slot.ActionResult
import org.ensodai.avalonmediacard.contract.slot.LayoutNode
import org.ensodai.avalonmediacard.contract.slot.ScreenStreamEvent
import org.ensodai.avalonmediacard.contract.slot.ServerAction
import org.ensodai.avalonmediacard.contract.slot.SlotId
import org.ensodai.avalonmediacard.contract.ui.navigation.Screen
import kotlin.reflect.KClass
import kotlin.uuid.Uuid

/**
 * Реестр сервисов для межплагинного взаимодействия.
 */
class ServiceRegistry {
    @PublishedApi
    internal val services = mutableMapOf<KClass<*>, Any>()

    fun <T : Any> registerInternalService(klass: KClass<T>, service: T) {
        services[klass] = service
    }

    inline fun <reified T : Any> registerInternalService(service: T) {
        services[T::class] = service
    }

    @Suppress("UNCHECKED_CAST")
    fun <T : Any> getInternalService(klass: KClass<T>): T? = services[klass] as? T

    inline fun <reified T : Any> getInternalService(): T? = services[T::class] as? T
}

/**
 * Реестр слотов плагина.
 * Плагин использует его для декларативного описания того, на каких экранах он работает.
 */
class SlotRegistry {
    val declarations: Map<KClass<out Screen>, List<SlotId>>
        get() = _declarations

    @PublishedApi
    internal val _declarations = mutableMapOf<KClass<out Screen>, List<SlotId>>()

    @PublishedApi
    internal val handlers = mutableMapOf<KClass<out Screen>, suspend (Screen, Uuid?) -> ScreenSlots>()

    @PublishedApi
    internal val manifestLayoutBuilders = mutableMapOf<KClass<out Screen>, suspend (Uuid?) -> List<LayoutNode>>()

    inline fun <reified T : Screen> declare(vararg slotIds: SlotId) {
        val existing = _declarations[T::class] ?: emptyList()
        _declarations[T::class] = (existing + slotIds).distinct()
    }

    inline fun <reified T : Screen> declare(
        slots: List<SlotId>,
        noinline manifestLayout: suspend (Uuid?) -> List<LayoutNode>
    ) {
        val existing = _declarations[T::class] ?: emptyList()
        _declarations[T::class] = (existing + slots).distinct()
        manifestLayoutBuilders[T::class] = manifestLayout
    }

    fun getManifestLayoutBuilder(screenClass: KClass<out Screen>): (suspend (Uuid?) -> List<LayoutNode>)? =
        manifestLayoutBuilders[screenClass]

    inline fun <reified T : Screen> onScreen(noinline handler: suspend (T, Uuid?) -> ScreenSlots) {
        handlers[T::class] = { screen, userId -> handler(screen as T, userId) }
    }

    suspend fun getScreenSlots(screen: Screen, userId: Uuid? = null): ScreenSlots? =
        handlers[screen::class]?.invoke(screen, userId)
}

data class ScreenSlots(
    val layout: List<LayoutNode> = emptyList(),
    val flow: Flow<ScreenStreamEvent>
)

/**
 * Реестр команд плагина.
 * Плагин использует его для регистрации обработчиков интерактивных действий от клиента.
 */
class ActionRegistry {
    val handlers = mutableMapOf<KClass<out ServerAction>, suspend (ServerAction, Uuid?) -> ActionResult>()

    inline fun <reified T : ServerAction> bind(noinline handler: suspend (T, Uuid?) -> ActionResult) {
        handlers[T::class] = { action, userId -> handler(action as T, userId) }
    }
}

/**
 * Реестр потоков (видео/аудио) плагина.
 */
class StreamRegistry(
    private val fallbackProvider: (suspend (MediaKey, String, Uuid?, String?) -> List<MediaStream>?)? = null,
    private val fallbackPreparer: (suspend (MediaStream, Uuid?) -> MediaStream?)? = null
) {
    private var provider: ((MediaKey, Int?, Int?, Uuid?) -> Flow<MediaStream>)? = null
    private var preparer: (suspend (MediaStream, Uuid?) -> MediaStream)? = null
    private var playlistProvider: (suspend (MediaKey, String, Uuid?) -> List<MediaStream>)? = null

    fun onMedia(handler: (MediaKey, Int?, Int?, Uuid?) -> Flow<MediaStream>) {
        provider = handler
    }

    fun onPrepare(handler: suspend (MediaStream, Uuid?) -> MediaStream) {
        preparer = handler
    }

    fun onPlaylist(handler: suspend (MediaKey, String, Uuid?) -> List<MediaStream>) {
        playlistProvider = handler
    }

    fun getStreams(
        key: MediaKey,
        season: Int?,
        episode: Int?,
        userId: Uuid?
    ): Flow<MediaStream>? = provider?.invoke(key, season, episode, userId)

    suspend fun prepareStream(stream: MediaStream, userId: Uuid? = null): MediaStream? =
        preparer?.invoke(stream, userId) ?: fallbackPreparer?.invoke(stream, userId)

    suspend fun prepareDirectStream(stream: MediaStream, userId: Uuid? = null): MediaStream? =
        preparer?.invoke(stream, userId)

    suspend fun getPlaylist(
        key: MediaKey,
        sourceId: String,
        userId: Uuid? = null,
        providerId: String? = null
    ): List<MediaStream>? =
        playlistProvider?.invoke(key, sourceId, userId) ?: fallbackProvider?.invoke(key, sourceId, userId, providerId)

    suspend fun getDirectPlaylist(key: MediaKey, sourceId: String, userId: Uuid? = null): List<MediaStream>? =
        playlistProvider?.invoke(key, sourceId, userId)
}

class SidebarRegistry {
    private var provider: ((Uuid?) -> Flow<List<SidebarItem>>)? = null

    fun onSidebar(handler: (Uuid?) -> Flow<List<SidebarItem>>) {
        provider = handler
    }

    fun getFlow(userId: Uuid?): Flow<List<SidebarItem>>? = provider?.invoke(userId)
}
