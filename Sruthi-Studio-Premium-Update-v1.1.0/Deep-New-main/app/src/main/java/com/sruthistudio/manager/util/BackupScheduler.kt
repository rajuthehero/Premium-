
package com.sruthistudio.manager.util

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit
import com.sruthistudio.manager.worker.BackupWorker

object BackupScheduler {

    private const val PERIODIC_BACKUP =
        "sruthi_periodic_backup"

    private const val IMMEDIATE_BACKUP =
        "sruthi_immediate_backup"

    private fun constraints() =
        Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

    // Every 12 hours
    fun schedule(context: Context) {

        val request =
            PeriodicWorkRequestBuilder<BackupWorker>(
                12, TimeUnit.HOURS
            )
                .setConstraints(constraints())
                .setBackoffCriteria(
                    androidx.work.BackoffPolicy.EXPONENTIAL,
                    30,
                    TimeUnit.SECONDS
                )
                .build()

        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(
                PERIODIC_BACKUP,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
    }

    // Backup when app moves to background
    fun backupNow(context: Context) {

        val request =
            OneTimeWorkRequestBuilder<BackupWorker>()
                .setConstraints(constraints())
                .setBackoffCriteria(
                    androidx.work.BackoffPolicy.EXPONENTIAL,
                    30,
                    TimeUnit.SECONDS
                )
                .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(
                IMMEDIATE_BACKUP,
                ExistingWorkPolicy.KEEP,
                request
            )
    }

    // Stop all automatic backup jobs
    fun cancel(context: Context) {

        WorkManager.getInstance(context)
            .cancelUniqueWork(PERIODIC_BACKUP)

        WorkManager.getInstance(context)
            .cancelUniqueWork(IMMEDIATE_BACKUP)
    }
}
