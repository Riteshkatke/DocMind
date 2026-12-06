package com.docmind.di

import android.content.Context
import androidx.room.Room
import com.docmind.data.local.AppDatabase
import com.docmind.data.local.ChatMessageDao
import com.docmind.data.local.DocumentDao
import com.docmind.data.local.DocumentPageDao
import com.docmind.data.remote.AiApi
import com.docmind.data.remote.AiService
import com.docmind.data.remote.BackendAiService
import com.docmind.data.repository.DocumentRepositoryImpl
import com.docmind.domain.repository.DocumentRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "docmind.db").build()

    @Provides fun provideDocumentDao(database: AppDatabase): DocumentDao = database.documentDao()
    @Provides fun provideDocumentPageDao(database: AppDatabase): DocumentPageDao = database.documentPageDao()
    @Provides fun provideChatMessageDao(database: AppDatabase): ChatMessageDao = database.chatMessageDao()

    @Provides
    @Singleton
    fun provideDocumentRepository(repository: DocumentRepositoryImpl): DocumentRepository = repository

    @Provides
    @Singleton
    fun provideHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .build()

    @Provides
    @Singleton
    fun provideAiApi(client: OkHttpClient): AiApi = Retrofit.Builder()
        .baseUrl("https://invalid.docmind.local/")
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create())
        .build()
        .create(AiApi::class.java)

    @Provides
    @Singleton
    fun provideAiService(service: BackendAiService): AiService = service
}
