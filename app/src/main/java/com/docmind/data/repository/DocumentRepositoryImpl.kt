package com.docmind.data.repository

import android.content.Context
import android.net.Uri
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.docmind.data.local.AppDatabase
import com.docmind.data.local.ChatMessageDao
import com.docmind.data.local.ChatMessageEntity
import com.docmind.data.local.DocumentDao
import com.docmind.data.local.DocumentEntity
import com.docmind.data.local.DocumentPageDao
import com.docmind.data.local.DocumentPageEntity
import com.docmind.data.utils.PdfStorage
import com.docmind.data.worker.DocumentTextExtractionWorker
import com.docmind.domain.repository.DocumentRepository
import com.docmind.domain.repository.ImportReport
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject

class DocumentRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: AppDatabase,
    private val documentDao: DocumentDao,
    private val pageDao: DocumentPageDao,
    private val chatDao: ChatMessageDao,
    private val storage: PdfStorage
) : DocumentRepository {
    override fun observeDocuments(): Flow<List<DocumentEntity>> = documentDao.observeAll()
    override fun observeDocument(id: Long): Flow<DocumentEntity?> = documentDao.observeById(id)
    override fun searchDocuments(query: String): Flow<List<DocumentEntity>> = documentDao.search(query.trim())
    override fun observeChat(id: Long): Flow<List<ChatMessageEntity>> = chatDao.observeForDocument(id)

    override suspend fun importDocuments(uris: List<Uri>, onProgress: suspend (Int, Int) -> Unit): ImportReport =
        withContext(Dispatchers.IO) {
            val imported = mutableListOf<DocumentEntity>()
            val duplicates = mutableListOf<String>()
            val failures = mutableListOf<String>()
            uris.forEachIndexed { index, uri ->
                try {
                    val result = storage.import(uri)
                    if (documentDao.findByHash(result.contentHash) != null) {
                        storage.delete(result.localFile.path)
                        duplicates += result.displayName
                    } else {
                        val now = System.currentTimeMillis()
                        val document = DocumentEntity(
                            title = result.displayName.substringBeforeLast('.'),
                            originalFileName = result.displayName,
                            localFilePath = result.localFile.absolutePath,
                            fileSize = result.fileSize,
                            pageCount = result.pageCount,
                            dateAdded = now,
                            contentHash = result.contentHash
                        )
                        val id = documentDao.insert(document)
                        val saved = document.copy(id = id)
                        imported += saved
                        enqueueTextExtraction(saved)
                    }
                } catch (error: Exception) {
                    failures += error.message ?: "Could not import file."
                }
                onProgress(index + 1, uris.size)
            }
            ImportReport(imported, duplicates, failures)
        }

    override suspend fun deleteDocument(document: DocumentEntity) = withContext(Dispatchers.IO) {
        documentDao.delete(document)
        storage.delete(document.localFilePath)
    }

    override suspend fun markOpened(id: Long) = documentDao.markOpened(id, System.currentTimeMillis())

    override suspend fun getPages(id: Long): List<DocumentPageEntity> = pageDao.getForDocument(id)

    override suspend fun savePages(pages: List<DocumentPageEntity>) = pageDao.insertAll(pages)

    override suspend fun updateSummary(id: Long, summary: String?, description: String?, keywords: String?, status: String) =
        documentDao.updateSummary(id, summary, description, keywords, status)

    override suspend fun saveChatMessage(message: ChatMessageEntity) = chatDao.insert(message)

    private fun enqueueTextExtraction(document: DocumentEntity) {
        val input = Data.Builder()
            .putLong(DocumentTextExtractionWorker.KEY_DOCUMENT_ID, document.id)
            .putString(DocumentTextExtractionWorker.KEY_PATH, document.localFilePath)
            .build()
        val request = OneTimeWorkRequestBuilder<DocumentTextExtractionWorker>()
            .setInputData(input)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "extract_text_${document.id}",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}
