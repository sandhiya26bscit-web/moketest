package com.translia.dictionary

import android.app.Application
import com.translia.dictionary.di.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class TransliaApp : Application() {

    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            container.dictionaryRepository.ensureSeeded()
        }
    }

    override fun onTerminate() {
        container.speechManager.shutdown()
        super.onTerminate()
    }
}
