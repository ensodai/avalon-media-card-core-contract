package org.ensodai.avalonmediacard.contract.plugins

import kotlinx.coroutines.flow.Flow
import org.ensodai.avalonmediacard.contract.model.AffinityVector
import org.ensodai.avalonmediacard.contract.model.DynamicSection
import org.ensodai.avalonmediacard.contract.model.MediaKey
import org.ensodai.avalonmediacard.contract.model.UserSettingsDto
import org.ensodai.avalonmediacard.contract.slot.SlotUpdate
import kotlin.uuid.Uuid

interface UserFeedCacheProvider {
    suspend fun getSections(userId: Uuid, scope: String, language: String = "ru-RU"): List<DynamicSection>?
    suspend fun saveSections(userId: Uuid, scope: String, language: String = "ru-RU", sections: List<DynamicSection>)
    suspend fun invalidateUser(userId: Uuid)
    suspend fun invalidateAll()
}

/**
 * Интерфейс для отправки асинхронных обновлений слотов от плагинов в ядро.
 */
interface SlotUpdater {
    suspend fun emitSlotUpdate(userId: Uuid, key: MediaKey, update: SlotUpdate)
}

object DummySlotUpdater : SlotUpdater {
    override suspend fun emitSlotUpdate(userId: Uuid, key: MediaKey, update: SlotUpdate) {}
}

interface UserGlobalSettingsProvider {
    suspend fun getUserSettings(userId: Uuid): UserSettingsDto?
}

interface AffinityVectorStore {
    val vectorUpdates: Flow<Uuid>
    suspend fun getVector(userId: Uuid): AffinityVector?
    suspend fun saveVector(userId: Uuid, vector: AffinityVector, eventCount: Int)
    suspend fun getPendingUsers(limit: Int): List<Uuid>
    suspend fun getUserEventCount(userId: Uuid): Int
    suspend fun getCachedEventCount(userId: Uuid): Int?
}

interface GenreDictionaryProvider {
    suspend fun getLocalizedGenres(language: String = "ru"): Map<String, String>
}
