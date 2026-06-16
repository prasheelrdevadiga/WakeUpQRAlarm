package com.prasheel.wakeupqralarm.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import com.prasheel.wakeupqralarm.receiver.AlarmReceiver
import java.util.Calendar

class AlarmScheduler(
    private val context: Context
) {

    fun scheduleAlarm(
        hour: Int,
        minute: Int,
        repeat: Boolean = false
    ) {

        val alarmManager =
            context.getSystemService(
                Context.ALARM_SERVICE
            ) as AlarmManager

        val intent = Intent(
            context,
            AlarmReceiver::class.java
        ).apply {

            putExtra(
                "hour",
                hour
            )

            putExtra(
                "minute",
                minute
            )

            putExtra(
                "repeat",
                repeat
            )
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            hour * 100 + minute,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {

            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            if (before(Calendar.getInstance())) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        Log.d(
            "WakeUpQRAlarm",
            "Scheduling alarm for ${calendar.time}"
        )

        try {

            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )

            Log.d(
                "WakeUpQRAlarm",
                "Alarm scheduled successfully"
            )

        } catch (e: SecurityException) {

            Log.e(
                "WakeUpQRAlarm",
                "Failed to schedule alarm",
                e
            )
        }
    }
}