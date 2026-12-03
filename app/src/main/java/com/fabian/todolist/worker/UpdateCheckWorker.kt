package com.fabian.todolist.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.fabian.todolist.data.update.UpdateStatus
import com.fabian.todolist.di.AppSingletonEntryPoint
import dagger.hilt.android.EntryPointAccessors

class UpdateCheckWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences("fabitodo_preferences", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("auto_update_check_enabled", true)) {
            return Result.success()
        }

        val entryPoint = EntryPointAccessors.fromApplication(
            applicationContext,
            AppSingletonEntryPoint::class.java
        )
        val updateManager = entryPoint.appUpdateManager()

        return try {
            val result = updateManager.checkForUpdates(notifyIfAvailable = true)
            if (result.status == UpdateStatus.NETWORK_ERROR) {
                Result.retry()
            } else {
                Result.success()
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
