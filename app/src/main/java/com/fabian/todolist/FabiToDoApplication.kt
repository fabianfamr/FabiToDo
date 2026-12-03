package com.fabian.todolist

import android.app.Application
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.fabian.todolist.util.NotificationChannelManager
import com.fabian.todolist.worker.TrashCleanupWorker
import com.fabian.todolist.worker.UpdateCheckWorker
import dagger.hilt.android.HiltAndroidApp
import java.util.concurrent.TimeUnit

@HiltAndroidApp
class FabiToDoApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationChannelManager.ensureAllChannels(this)
        scheduleTrashCleanup()
        scheduleUpdateChecks()
    }

    private fun scheduleTrashCleanup() {
        try {
            val constraints = Constraints.Builder()
                .setRequiresBatteryNotLow(true)
                .build()

            val cleanupRequest = PeriodicWorkRequestBuilder<TrashCleanupWorker>(
                24, TimeUnit.HOURS
            )
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "TrashCleanupPeriodicWork",
                ExistingPeriodicWorkPolicy.UPDATE,
                cleanupRequest
            )
        } catch (e: Exception) {
            android.util.Log.e("Application", "Failed to schedule periodic trash cleanup", e)
        }
    }

    private fun scheduleUpdateChecks() {
        try {
            val prefs = getSharedPreferences("fabitodo_preferences", MODE_PRIVATE)
            val workManager = WorkManager.getInstance(this)
            if (!prefs.getBoolean("auto_update_check_enabled", true)) {
                workManager.cancelUniqueWork("FabiToDoUpdateCheckPeriodicWork")
                return
            }

            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true)
                .build()

            val updateRequest = PeriodicWorkRequestBuilder<UpdateCheckWorker>(
                24, TimeUnit.HOURS,
                2, TimeUnit.HOURS
            )
                .setConstraints(constraints)
                .build()

            workManager.enqueueUniquePeriodicWork(
                "FabiToDoUpdateCheckPeriodicWork",
                ExistingPeriodicWorkPolicy.KEEP,
                updateRequest
            )
        } catch (e: Exception) {
            android.util.Log.e("Application", "Failed to schedule periodic update checks", e)
        }
    }
}
