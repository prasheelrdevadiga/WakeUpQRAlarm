package com.prasheel.wakeupqralarm.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.prasheel.wakeupqralarm.AlarmActivity
import com.prasheel.wakeupqralarm.alarm.AlarmScheduler
import com.prasheel.wakeupqralarm.service.AlarmService

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {

        Log.d(
            "WakeUpQRAlarm",
            "AlarmReceiver triggered"
        )

        val hour =
            intent.getIntExtra(
                "hour",
                0
            )

        val minute =
            intent.getIntExtra(
                "minute",
                0
            )

        val repeat =
            intent.getBooleanExtra(
                "repeat",
                false
            )

        if (repeat) {

            AlarmScheduler(context)
                .scheduleAlarm(
                    hour,
                    minute,
                    true
                )

            Log.d(
                "WakeUpQRAlarm",
                "Repeating alarm rescheduled"
            )
        }

        val serviceIntent = Intent(
            context,
            AlarmService::class.java
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            context.startForegroundService(
                serviceIntent
            )

        } else {

            context.startService(
                serviceIntent
            )
        }

        val alarmIntent = Intent(
            context,
            AlarmActivity::class.java
        ).apply {

            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP
            )
        }

        context.startActivity(
            alarmIntent
        )
    }
}