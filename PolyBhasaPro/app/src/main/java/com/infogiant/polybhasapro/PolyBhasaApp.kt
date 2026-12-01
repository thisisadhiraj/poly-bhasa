package com.infogiant.polybhasapro

import android.app.Application
import com.infogiant.polybhasapro.data.local.AssetDatabaseLoader
import com.infogiant.polybhasapro.reminder.DailyReminderWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class PolyBhasaApp : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        DailyReminderWorker.ensureNotificationChannel(this)
        appScope.launch {
            AssetDatabaseLoader.loadDatabase(this@PolyBhasaApp)
        }
    }
}
