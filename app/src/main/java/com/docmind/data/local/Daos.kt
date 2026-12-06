package com.docmind.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DocumentDao {
    @Query("SELECT * FROM documents ORDER BY COALESCE(lastOpened, dateAdded) DESC")
    fun observeAll(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<DocumentEntity?>

    @Query("SELECT * FROM documents WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): DocumentEntity?

    @Query(
        """SELECT DISTINCT d.* FROM documents d
           LEFT JOIN document_pages p ON p.documentId = d.id
           WHERE :query = '' OR d.title LIKE '%' || :query || '%'
              OR d.originalFileName LIKE '%' || :query || '%'
              OR COALESCE(d.description, '') LIKE '%' || :query || '%'
              OR COALESCE(d.keywords, '') LIKE '%' || :query || '%'
              OR COALESCE(p.extractedText, '') LIKE '%' || :query || '%'
           ORDER BY COALESCE(d.lastOpened, d.dateAdded) DESC"""
    )
    fun search(query: String): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE contentHash = :hash LIMIT 1")
    suspend fun findByHash(hash: String): DocumentEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(document: DocumentEntity): Long

    @Update
    suspend fun update(document: DocumentEntity)

    @Delete
    suspend fun delete(document: DocumentEntity)

    @Query("UPDATE documents SET lastOpened = :timestamp WHERE id = :id")
    suspend fun markOpened(id: Long, timestamp: Long)

    @Query("UPDATE documents SET summary = :summary, description = :description, keywords = :keywords, summaryStatus = :status WHERE id = :id")
    suspend fun updateSummary(id: Long, summary: String?, description: String?, keywords: String?, status: String)
}

@Dao
interface DocumentPageDao {
    @Query("SELECT * FROM document_pages WHERE documentId = :documentId ORDER BY pageNumber")
    suspend fun getForDocument(documentId: Long): List<DocumentPageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(pages: List<DocumentPageEntity>)

    @Query("DELETE FROM document_pages WHERE documentId = :documentId")
    suspend fun deleteForDocument(documentId: Long)
}

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages WHERE documentId = :documentId ORDER BY timestamp ASC")
    fun observeForDocument(documentId: Long): Flow<List<ChatMessageEntity>>

    @Insert
    suspend fun insert(message: ChatMessageEntity)
}
