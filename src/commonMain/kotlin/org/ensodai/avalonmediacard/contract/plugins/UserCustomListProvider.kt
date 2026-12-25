package org.ensodai.avalonmediacard.contract.plugins

import org.ensodai.avalonmediacard.contract.model.MediaKey
import kotlin.uuid.Uuid

data class CustomListStatus(
    val id: String,
    val name: String,
    val isAdded: Boolean,
    val iconName: String? = null
)

data class CustomListInfo(
    val id: Uuid,
    val name: String,
    val itemCount: Int = 0,
    val iconName: String? = null
)

interface UserCustomListProvider {
    fun observeUserLists(userId: Uuid): kotlinx.coroutines.flow.Flow<List<CustomListInfo>>
    fun observeListItems(listId: Uuid): kotlinx.coroutines.flow.Flow<List<MediaKey>>
    suspend fun getCustomListsWithStatus(userId: Uuid, mediaKey: MediaKey): List<CustomListStatus>
    suspend fun toggleList(userId: Uuid, listId: String, mediaKey: MediaKey)
    suspend fun createList(userId: Uuid, listName: String, mediaKey: MediaKey)
    suspend fun updateList(userId: Uuid, listId: Uuid, name: String, iconName: String?): Boolean = false
}
