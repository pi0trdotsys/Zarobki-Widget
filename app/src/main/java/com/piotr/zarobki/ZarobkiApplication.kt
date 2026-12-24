package com.piotr.zarobki

import android.app.Application
import android.content.res.Configuration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Pilnuje języka także wtedy, gdy ekran aplikacji jest zamknięty, a zmiana przychodzi z ustawień telefonu. */
class ZarobkiApplication : Application() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        val before = AppLanguage.polish
        AppLanguage.refresh(this)
        if (AppLanguage.polish != before) scope.launch { updateAllWidgetInstances(this@ZarobkiApplication) }
    }
}
