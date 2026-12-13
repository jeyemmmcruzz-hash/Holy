package com.example.di

import android.content.Context
import com.example.data.ai.HolyWordAiRepository
import com.example.data.bible.BibleApiClient
import com.example.data.bible.BibleRepository
import com.example.data.local.HolyWordDatabase
import com.example.data.network.ConnectivityMonitor
import com.example.data.offline.OfflineAssistantEngine
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.sync.HybridSyncManager

class HolyWordContainer(context: Context) {
    private val appContext = context.applicationContext

    private val database: HolyWordDatabase by lazy {
        HolyWordDatabase.getInstance(appContext)
    }

    val connectivityMonitor: ConnectivityMonitor by lazy {
        ConnectivityMonitor(appContext)
    }

    val preferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(appContext)
    }

    val bibleRepository: BibleRepository by lazy {
        BibleRepository(
            apiService = BibleApiClient.createService(appContext),
            dao = database.bibleDao()
        )
    }

    val offlineAssistantEngine: OfflineAssistantEngine by lazy {
        OfflineAssistantEngine(
            context = appContext,
            bibleDao = database.bibleDao()
        )
    }

    val aiRepository: HolyWordAiRepository by lazy {
        HolyWordAiRepository()
    }

    val syncManager: HybridSyncManager by lazy {
        HybridSyncManager(
            connectivityMonitor = connectivityMonitor,
            bibleRepository = bibleRepository,
            preferencesRepository = preferencesRepository
        )
    }
}
