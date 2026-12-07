
package com.sruthistudio.manager.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.sruthistudio.manager.database.SruthiStudioDatabase
import com.sruthistudio.manager.util.BackupUtils

class BackupWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val account = GoogleSignIn.getLastSignedInAccount(
                applicationContext
            ) ?: return Result.failure()

            val db = SruthiStudioDatabase.getInstance(
                applicationContext
            )

            val json = BackupUtils.exportData(db)

            val success = BackupUtils.uploadBackupToDrive(
                applicationContext,
                account,
                json
            )

            if (success) {
                applicationContext.getSharedPreferences(
                    "backup_status",
                    Context.MODE_PRIVATE
                ).edit()
                    .putLong(
                        "last_backup_time",
                        System.currentTimeMillis()
                    )
                    .putBoolean("last_backup_success", true)
                    .apply()

                Result.success()
            } else {
                Result.retry()
            }

        } catch (e: Exception) {
            Result.retry()
        }
    }
}
