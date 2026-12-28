package com.jebengokree.pos

import android.app.Application
import com.jebengokree.pos.backup.DailyBackupWorker
import com.jebengokree.pos.data.local.AppDatabase
import com.jebengokree.pos.worker.CateringReminderWorker

class JebengOkreeApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }

    override fun onCreate() {
        super.onCreate()
        DailyBackupWorker.scheduleMidnightBackup(this)
        CateringReminderWorker.schedulePeriodicCheck(this)
    }
}
