package com.docmind.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "documents",
    indices = [Index(value = ["contentHash"], unique = true), Index(value = ["dateAdded"])]
)
data class DocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val originalFileName: String,
    val localFilePath: String,
    val fileSize: Long,
    val pageCount: Int,
    val dateAdded: Long,
    val lastOpened: Long? = null,
    val description: String? = null,
    val summary: String? = null,
    val summaryStatus: String = SummaryStatus.NOT_STARTED.name,
    val category: String = "Uncategorized",
    val keywords: String? = null,
    val contentHash: String
)

@Entity(
    tableName = "document_pages",
    foreignKeys = [
        ForeignKey(
            entity = DocumentEntity::class,
            parentColumns = ["id"],
            childColumns = ["documentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["documentId", "pageNumber"], unique = true)]
)
data class DocumentPageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val documentId: Long,
    val pageNumber: Int,
    val extractedText: String
)

@Entity(
    tableName = "chat_messages",
    foreignKeys = [
        ForeignKey(
            entity = DocumentEntity::class,
            parentColumns = ["id"],
            childColumns = ["documentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["documentId", "timestamp"])]
)
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val documentId: Long,
    val message: String,
    val response: String,
    val timestamp: Long,
    val messageType: String = "QUESTION"
)

enum class SummaryStatus { NOT_STARTED, PROCESSING, READY, FAILED }
