package com.example.widget

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.model.CountdownCalculator
import java.util.concurrent.TimeUnit

/**
 * Schedules reliable local-midnight widget refreshes via WorkManager without requiring
 * restricted exact alarm permissions.
 */
object MidnightRefreshScheduler {

    private const val MIDNIGHT_ONE_TIME_WORK = "daymark_midnight_refresh_next"
    private const val PERIODIC_FALLBACK_WORK = "daymark_periodic_refresh_safety"

    fun scheduleNextMidnightRefresh(context: Context) {
        val workManager = WorkManager.getInstance(context.applicationContext)
        val delayMillis = CountdownCalculator.millisUntilNextLocalMidnight()

        val nextMidnightWork = OneTimeWorkRequestBuilder<MidnightRefreshWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .build()

        workManager.enqueueUniqueWork(
            MIDNIGHT_ONE_TIME_WORK,
            ExistingWorkPolicy.REPLACE,
            nextMidnightWork,
        )

        val fallbackPeriodic = PeriodicWorkRequestBuilder<MidnightRefreshWorker>(
            12,
            TimeUnit.HOURS,
        ).build()

        workManager.enqueueUniquePeriodicWork(
            PERIODIC_FALLBACK_WORK,
            ExistingPeriodicWorkPolicy.KEEP,
            fallbackPeriodic,
        )
    }

    fun cancelScheduledRefreshes(context: Context) {
        val workManager = WorkManager.getInstance(context.applicationContext)
        workManager.cancelUniqueWork(MIDNIGHT_ONE_TIME_WORK)
        workManager.cancelUniqueWork(PERIODIC_FALLBACK_WORK)
    }
}
