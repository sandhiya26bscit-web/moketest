package com.translia.dictionary.di

import android.content.Context
import com.translia.dictionary.data.local.DictionaryDatabaseHelper
import com.translia.dictionary.data.preferences.UserPreferencesRepository
import com.translia.dictionary.data.repository.DictionaryRepositoryImpl
import com.translia.dictionary.data.speech.SpeechManager
import com.translia.dictionary.domain.repository.DictionaryRepository

class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    private val databaseHelper: DictionaryDatabaseHelper by lazy {
        DictionaryDatabaseHelper(appContext)
    }

    val dictionaryRepository: DictionaryRepository by lazy {
        DictionaryRepositoryImpl(appContext, databaseHelper)
    }

    val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(appContext)
    }

    val speechManager: SpeechManager by lazy {
        SpeechManager(appContext)
    }
}
