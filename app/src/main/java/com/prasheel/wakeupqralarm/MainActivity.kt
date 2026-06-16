package com.prasheel.wakeupqralarm

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.prasheel.wakeupqralarm.alarm.AlarmState
import com.prasheel.wakeupqralarm.database.DatabaseProvider
import com.prasheel.wakeupqralarm.repository.AlarmRepository
import com.prasheel.wakeupqralarm.ui.AppNavigation
import com.prasheel.wakeupqralarm.ui.theme.WakeUpQRAlarmTheme
import com.prasheel.wakeupqralarm.viewmodel.AlarmViewModel
import com.prasheel.wakeupqralarm.viewmodel.AlarmViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (AlarmState.isAlarmRunning) {

            startActivity(
                Intent(
                    this,
                    AlarmActivity::class.java
                )
            )

            finish()
            return
        }

        enableEdgeToEdge()

        setContent {

            val database =
                DatabaseProvider.getDatabase(
                    applicationContext
                )

            val repository =
                AlarmRepository(
                    database.alarmDao()
                )

            val factory =
                AlarmViewModelFactory(
                    repository
                )

            val alarmViewModel: AlarmViewModel =
                viewModel(
                    factory = factory
                )

            WakeUpQRAlarmTheme {

                AppNavigation(
                    viewModel = alarmViewModel
                )
            }
        }
    }
}