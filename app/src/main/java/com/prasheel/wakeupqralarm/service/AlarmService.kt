package com.prasheel.wakeupqralarm.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.prasheel.wakeupqralarm.AlarmActivity
import com.prasheel.wakeupqralarm.R
import com.prasheel.wakeupqralarm.alarm.AlarmState
import android.os.PowerManager
class AlarmService : Service() {

    private var wakeLock: PowerManager.WakeLock? = null
    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null

    private var audioManager: AudioManager? = null

    private val volumeHandler =
        Handler(Looper.getMainLooper())

    private lateinit var volumeRunnable: Runnable

    private var maxAlarmVolume = 0

    override fun onCreate() {
        super.onCreate()

        AlarmState.isAlarmRunning = true
        val powerManager =
            getSystemService(POWER_SERVICE) as PowerManager

        @Suppress("DEPRECATION")
        wakeLock = powerManager.newWakeLock(
            PowerManager.FULL_WAKE_LOCK or
                    PowerManager.ACQUIRE_CAUSES_WAKEUP or
                    PowerManager.ON_AFTER_RELEASE,
            "WakeUpQRAlarm:AlarmWakeLock"
        )



        wakeLock?.acquire(60_000L)
        val alarmIntent = Intent(
            this,
            AlarmActivity::class.java
        ).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP
            )
        }

        startActivity(alarmIntent)

        createNotificationChannel()

        val activityIntent = Intent(
            this,
            AlarmActivity::class.java
        )

        val pendingIntent =
            PendingIntent.getActivity(
                this,
                0,
                activityIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )

        val notification: Notification =
            NotificationCompat.Builder(
                this,
                "alarm_channel"
            )
                .setContentTitle(
                    "WakeUp QR Alarm"
                )
                .setContentText(
                    "Alarm Running - Tap To Return"
                )
                .setSmallIcon(
                    R.mipmap.ic_launcher
                )
                .setContentIntent(
                    pendingIntent
                )
                .setPriority(
                    NotificationCompat.PRIORITY_MAX
                )
                .setCategory(
                    NotificationCompat.CATEGORY_ALARM
                )
                .setFullScreenIntent(
                    pendingIntent,
                    true
                )

                .setOngoing(true)
                .build()

        startForeground(
            1,
            notification
        )

        audioManager =
            getSystemService(
                AUDIO_SERVICE
            ) as AudioManager

        maxAlarmVolume =
            audioManager!!.getStreamMaxVolume(
                AudioManager.STREAM_MUSIC
            )

        audioManager?.setStreamVolume(
            AudioManager.STREAM_MUSIC,
            maxAlarmVolume,
            0
        )

        volumeRunnable = object : Runnable {

            override fun run() {

                val currentVolume =
                    audioManager?.getStreamVolume(
                        AudioManager.STREAM_MUSIC
                    ) ?: 0

                if (currentVolume < maxAlarmVolume) {

                    audioManager?.setStreamVolume(
                        AudioManager.STREAM_MUSIC,
                        maxAlarmVolume,
                        0
                    )
                }

                volumeHandler.postDelayed(
                    this,
                    500
                )
            }
        }

        volumeHandler.post(
            volumeRunnable
        )

        mediaPlayer = MediaPlayer.create(
            this,
            android.provider.Settings.System.DEFAULT_ALARM_ALERT_URI
        )

        mediaPlayer?.setVolume(
            1.0f,
            1.0f
        )

        mediaPlayer?.isLooping = true
        mediaPlayer?.start()

        vibrator =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

                val vibratorManager =
                    getSystemService(
                        VIBRATOR_MANAGER_SERVICE
                    ) as VibratorManager

                vibratorManager.defaultVibrator

            } else {

                @Suppress("DEPRECATION")
                getSystemService(
                    VIBRATOR_SERVICE
                ) as Vibrator
            }

        vibrator?.vibrate(
            VibrationEffect.createWaveform(
                longArrayOf(
                    0,
                    1000,
                    1000
                ),
                0
            )
        )
    }

    override fun onDestroy() {
        super.onDestroy()


        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null

        vibrator?.cancel()

        volumeHandler.removeCallbacksAndMessages(
            null
        )
        wakeLock?.release()
        wakeLock = null

        AlarmState.isAlarmRunning = false
    }

    override fun onBind(
        intent: Intent?
    ): IBinder? = null

    private fun createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel =
                NotificationChannel(
                    "alarm_channel",
                    "Alarm Channel",
                    NotificationManager.IMPORTANCE_HIGH
                )

            val manager =
                getSystemService(
                    NotificationManager::class.java
                )

            manager.createNotificationChannel(
                channel
            )
        }
    }
}