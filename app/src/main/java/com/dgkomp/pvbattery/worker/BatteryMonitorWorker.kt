package com.dgkomp.pvbattery.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.dgkomp.pvbattery.data.PvApiClient
import com.dgkomp.pvbattery.data.SettingsStore
import com.dgkomp.pvbattery.notification.NotificationHelper
import kotlinx.coroutines.flow.first

class BatteryMonitorWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): androidx.work.ListenableWorker.Result {
        val settingsStore = SettingsStore(applicationContext)
        val settings = settingsStore.settingsFlow.first()
        if (settings.apiUrl.isBlank()) return androidx.work.ListenableWorker.Result.success()

        val notificationHelper = NotificationHelper(applicationContext)
        notificationHelper.ensureChannel()

        val apiResult = PvApiClient().fetchBatteryStatus(settings.apiUrl, settings.apiToken)
        return apiResult.fold(
            onSuccess = { status ->
                when {
                    status.percent <= settings.lowThreshold -> {
                        notificationHelper.showAlert(
                            title = "Niski poziom baterii PV",
                            message = "Poziom spadł do ${status.percent}%."
                        )
                    }

                    status.percent >= settings.highThreshold -> {
                        notificationHelper.showAlert(
                            title = "Bateria PV prawie pełna",
                            message = "Poziom naładowania wynosi ${status.percent}%."
                        )
                    }
                }
                androidx.work.ListenableWorker.Result.success()
            },
            onFailure = { androidx.work.ListenableWorker.Result.retry() }
        )
    }

    companion object {
        const val WORK_NAME = "pv-battery-monitor-work"
    }
}
