package com.fabian.todolist.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.fabian.todolist.data.RepeatType
import com.fabian.todolist.data.Task
import com.fabian.todolist.receiver.ReminderReceiver
import java.util.Calendar
import kotlin.math.abs

object AlarmSchedulerHelper {

    private const val SNOOZE_CODE_MASK = 15

    val offsets = listOf(
        0L,                        // Exact time
        12 * 60 * 60 * 1000L,      // 12 hours before
        24 * 60 * 60 * 1000L,      // 1 day before
        48 * 60 * 60 * 1000L,      // 2 days before
        72 * 60 * 60 * 1000L       // 3 days before
    )

    fun getOffsetRequestCode(taskId: Int, index: Int): Int = (taskId shl 4) or (index and 0x0F)

    fun getSnoozeRequestCode(taskId: Int): Int = (taskId shl 4) or SNOOZE_CODE_MASK

    fun scheduleTaskAlarms(context: Context, task: Task) {
        if (task.id <= 0 || task.reminderTime == null || task.isCompleted || task.isDeleted) {
            return
        }

        val prefs = context.getSharedPreferences("fabitodo_preferences", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("global_notifications_enabled", true)) {
            return
        }

        // Clear any outdated alarms for this task before scheduling updated triggers.
        cancelTaskAlarms(context, task)

        val now = System.currentTimeMillis()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val exactDueTime = if (task.dueDate != null && task.dueTime != null) {
            try {
                val cal = Calendar.getInstance().apply { timeInMillis = task.dueDate }
                val parts = task.dueTime.split(":")
                if (parts.size == 2) {
                    cal.set(Calendar.HOUR_OF_DAY, parts[0].toInt())
                    cal.set(Calendar.MINUTE, parts[1].toInt())
                    cal.set(Calendar.SECOND, 0)
                    cal.set(Calendar.MILLISECOND, 0)
                    cal.timeInMillis
                } else null
            } catch (_: Exception) {
                null
            }
        } else null

        if (exactDueTime != null) {
            offsets.forEachIndexed { index, offset ->
                val triggerTime = exactDueTime - offset
                if (triggerTime > now) {
                    scheduleTrigger(
                        context = context,
                        alarmManager = alarmManager,
                        taskId = task.id,
                        requestCode = getOffsetRequestCode(task.id, index),
                        triggerTime = triggerTime,
                        exact = (offset == 0L)
                    )
                }
            }
        }

        // Schedule custom reminderTime (e.g., advance offset like 15/30 min, standalone reminder, or snooze)
        val reminderTrigger = task.reminderTime
        val alreadyCoveredByOffsets = exactDueTime != null && offsets.any { offset ->
            abs((exactDueTime - offset) - reminderTrigger) <= 1000L
        }
        if (reminderTrigger > now && !alreadyCoveredByOffsets) {
            scheduleTrigger(
                context = context,
                alarmManager = alarmManager,
                taskId = task.id,
                requestCode = getSnoozeRequestCode(task.id),
                triggerTime = reminderTrigger,
                exact = true
            )
        }
    }

    fun scheduleExactReminder(context: Context, taskId: Int, triggerTime: Long) {
        if (taskId <= 0 || triggerTime <= System.currentTimeMillis()) return
        val prefs = context.getSharedPreferences("fabitodo_preferences", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("global_notifications_enabled", true)) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        scheduleTrigger(
            context = context,
            alarmManager = alarmManager,
            taskId = taskId,
            requestCode = getSnoozeRequestCode(taskId),
            triggerTime = triggerTime,
            exact = true
        )
    }

    private fun scheduleTrigger(
        context: Context,
        alarmManager: AlarmManager,
        taskId: Int,
        requestCode: Int,
        triggerTime: Long,
        exact: Boolean
    ) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_TASK_REMINDER
            putExtra(ReminderReceiver.EXTRA_TASK_ID, taskId)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (exact) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
                    } else {
                        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
                    }
                } else {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
                }
            } else {
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
            }
        } catch (e: Exception) {
            Log.e("AlarmSchedulerHelper", "Failed to schedule alarm for task $taskId code $requestCode", e)
        }
    }

    fun cancelTaskAlarms(context: Context, task: Task) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        for (index in offsets.indices) {
            val intent = Intent(context, ReminderReceiver::class.java).apply {
                action = ReminderReceiver.ACTION_TASK_REMINDER
            }

            val requestCode = getOffsetRequestCode(task.id, index)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )

            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                pendingIntent.cancel()
            }
        }

        val snoozeIntent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_TASK_REMINDER
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            getSnoozeRequestCode(task.id),
            snoozeIntent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (snoozePendingIntent != null) {
            alarmManager.cancel(snoozePendingIntent)
            snoozePendingIntent.cancel()
        }
    }

    fun cancelAllAlarms(context: Context, tasks: List<Task>) {
        tasks.forEach { cancelTaskAlarms(context, it) }
    }

    fun rescheduleAllActiveAlarms(context: Context, tasks: List<Task>) {
        tasks.filter { it.reminderTime != null && !it.isCompleted && !it.isDeleted }
            .forEach { scheduleTaskAlarms(context, it) }
    }

    fun computeNextRepeatSchedule(task: Task): Pair<Long, Long?>? {
        if (!task.isRepeat || task.repeatType == RepeatType.NONE) return null
        val now = System.currentTimeMillis()
        val baseDue = task.dueDate ?: task.reminderTime ?: now
        val reminderOffsetMs = if (task.dueDate != null && task.reminderTime != null) {
            (task.dueDate - task.reminderTime).coerceAtLeast(0L)
        } else {
            0L
        }

        val dueCal = Calendar.getInstance().apply { timeInMillis = baseDue }
        val timeParts = task.dueTime?.split(":")
        val hour = timeParts?.getOrNull(0)?.toIntOrNull()
        val minute = timeParts?.getOrNull(1)?.toIntOrNull()

        var safety = 0
        var effectiveTimeMillis: Long
        do {
            when (task.repeatType) {
                RepeatType.DAILY -> dueCal.add(Calendar.DAY_OF_YEAR, 1)
                RepeatType.WEEKLY -> dueCal.add(Calendar.WEEK_OF_YEAR, 1)
                RepeatType.MONTHLY -> dueCal.add(Calendar.MONTH, 1)
                else -> return null
            }
            effectiveTimeMillis = if (hour != null && minute != null) {
                Calendar.getInstance().apply {
                    timeInMillis = dueCal.timeInMillis
                    set(Calendar.HOUR_OF_DAY, hour)
                    set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
            } else {
                dueCal.timeInMillis
            }
            safety++
        } while (effectiveTimeMillis <= now && safety < 3650)

        if (effectiveTimeMillis <= now) return null
        val nextDue = dueCal.timeInMillis
        val nextReminder = if (task.reminderTime != null) {
            (effectiveTimeMillis - reminderOffsetMs).coerceAtLeast(now + 1000L)
        } else {
            null
        }
        return nextDue to nextReminder
    }
}
