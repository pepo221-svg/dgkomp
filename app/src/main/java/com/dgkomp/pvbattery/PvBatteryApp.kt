package com.dgkomp.pvbattery

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.dgkomp.pvbattery.worker.BatteryMonitorWorker
import java.util.concurrent.TimeUnit

class PvBatteryApp : Application() {
    override fun onCreate() {
        super.onCreate()
        scheduleBackgroundMonitoring()
    }

    private fun scheduleBackgroundMonitoring() {
        val request = PeriodicWorkRequestBuilder<BatteryMonitorWorker>(15, TimeUnit.MINUTES).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            BatteryMonitorWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }
}
