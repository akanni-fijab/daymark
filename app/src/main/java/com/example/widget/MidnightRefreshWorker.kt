package com.example.widget

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class MidnightRefreshWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            DaymarkWidgetUpdater.refreshAllWidgets(applicationContext)
            MidnightRefreshScheduler.scheduleNextMidnightRefresh(applicationContext)
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
