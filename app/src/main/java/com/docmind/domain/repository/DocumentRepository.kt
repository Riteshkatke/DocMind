package com.docmind.domain.repository

import android.net.Uri
import com.docmind.data.local.ChatMessageEntity
import com.docmind.data.local.DocumentEntity
import com.docmind.data.local.DocumentPageEntity
import kotlinx.coroutines.flow.Flow

data class ImportReport(
    val imported: List<DocumentEntity> = emptyList(),
    val duplicates: List<String> = emptyList(),
    val failures: List<String> = emptyList()
)

interface DocumentRepository {
    fun observeDocuments(): Flow<List<DocumentEntity>>
    fun observeDocument(id: Long): Flow<DocumentEntity?>
    fun searchDocuments(query: String): Flow<List<DocumentEntity>>
    fun observeChat(id: Long): Flow<List<ChatMessageEntity>>
    suspend fun importDocuments(uris: List<Uri>, onProgress: suspend (Int, Int) -> Unit = { _, _ -> }): ImportReport
    suspend fun deleteDocument(document: DocumentEntity)
    suspend fun markOpened(id: Long)
    suspend fun getPages(id: Long): List<DocumentPageEntity>
    suspend fun savePages(pages: List<DocumentPageEntity>)
    suspend fun updateSummary(id: Long, summary: String?, description: String?, keywords: String?, status: String)
    suspend fun saveChatMessage(message: ChatMessageEntity)
}
