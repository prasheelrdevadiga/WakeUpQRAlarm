package com.prasheel.wakeupqralarm

import android.app.KeyguardManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.prasheel.wakeupqralarm.qr.AlarmQrScannerScreen
import com.prasheel.wakeupqralarm.service.AlarmService
import com.prasheel.wakeupqralarm.ui.screens.AlarmScreen

class AlarmActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {

            setShowWhenLocked(true)
            setTurnScreenOn(true)

            val keyguardManager =
                getSystemService(
                    KEYGUARD_SERVICE
                ) as KeyguardManager

            keyguardManager.requestDismissKeyguard(
                this,
                null
            )

        } else {

            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                        WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }

        setContent {

            var showScanner by remember {
                mutableStateOf(false)
            }

            if (showScanner) {

                AlarmQrScannerScreen(

                    onQrMatched = {

                        stopService(
                            Intent(
                                this,
                                AlarmService::class.java
                            )
                        )

                        finish()
                    },

                    onQrWrong = {
                        // Alarm continues
                    }
                )

            } else {

                AlarmScreen(
                    onScanQrClick = {
                        showScanner = true
                    }
                )
            }
        }
    }
}