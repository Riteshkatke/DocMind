package com.docmind.data.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.docmind.data.local.DocumentPageEntity
import com.docmind.data.local.DocumentPageDao
import com.docmind.data.utils.PdfTextExtractor
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@EntryPoint
@InstallIn(SingletonComponent::class)
interface TextExtractionDependencies {
    fun pageDao(): DocumentPageDao
    fun extractor(): PdfTextExtractor
}

class DocumentTextExtractionWorker(appContext: Context, workerParams: WorkerParameters) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val documentId = inputData.getLong(KEY_DOCUMENT_ID, -1L)
        val path = inputData.getString(KEY_PATH).orEmpty()
        if (documentId < 0 || path.isBlank()) return@withContext Result.failure()
        val file = File(path)
        if (!file.exists()) return@withContext Result.failure()
        runCatching {
            val dependencies = EntryPointAccessors.fromApplication(applicationContext, TextExtractionDependencies::class.java)
            val pages = dependencies.extractor().extractByPage(file).mapIndexed { index, text ->
                DocumentPageEntity(documentId = documentId, pageNumber = index + 1, extractedText = text)
            }
            dependencies.pageDao().insertAll(pages)
        }.fold(onSuccess = { Result.success() }, onFailure = { Result.retry() })
    }

    companion object {
        const val KEY_DOCUMENT_ID = "document_id"
        const val KEY_PATH = "path"
    }
}
