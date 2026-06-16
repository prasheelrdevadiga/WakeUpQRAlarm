package com.prasheel.wakeupqralarm.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.prasheel.wakeupqralarm.alarm.AlarmScheduler
import com.prasheel.wakeupqralarm.database.DatabaseProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {

        if (
            intent.action ==
            Intent.ACTION_BOOT_COMPLETED
        ) {

            Log.d(
                "WakeUpQRAlarm",
                "Device rebooted"
            )

            CoroutineScope(
                Dispatchers.IO
            ).launch {

                val database =
                    DatabaseProvider.getDatabase(
                        context
                    )

                val alarms =
                    database
                        .alarmDao()
                        .getEnabledAlarms()

                val scheduler =
                    AlarmScheduler(
                        context
                    )

                alarms.forEach { alarm ->

                    scheduler.scheduleAlarm(
                        alarm.hour,
                        alarm.minute,
                        alarm.repeat
                    )

                    Log.d(
                        "WakeUpQRAlarm",
                        "Restored alarm ${alarm.hour}:${alarm.minute}"
                    )
                }
            }
        }
    }
}