package com.prasheel.wakeupqralarm.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.prasheel.wakeupqralarm.alarm.AlarmScheduler
import com.prasheel.wakeupqralarm.database.AlarmEntity
import com.prasheel.wakeupqralarm.ui.components.TimePickerDialog
import com.prasheel.wakeupqralarm.viewmodel.AlarmViewModel
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Brush
import com.prasheel.wakeupqralarm.ui.components.WheelTimePicker
@Composable
fun AddAlarmScreen(
    navController: NavController,
    viewModel: AlarmViewModel
) {

    var selectedHour by remember {
        mutableStateOf(6)
    }

    var selectedMinute by remember {
        mutableStateOf(0)
    }
    var isPm by remember {
        mutableStateOf(false)
    }


    var repeatDaily by remember {
        mutableStateOf(false)
    }

    val context = LocalContext.current

    val alarmScheduler = remember {
        AlarmScheduler(context)
    }



    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF050505),
                        Color(0xFF111827),
                        Color.Black
                    )
                )
            )
            .padding(16.dp),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "SET ALARM",
            color = Color(0xFF00E5FF),
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),

            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(alpha = 0.08f)
            )
        ) {

            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text =
                        String.format(
                            java.util.Locale.getDefault(),
                            "%02d:%02d %s",
                            selectedHour,
                            selectedMinute,
                            if (isPm) "PM" else "AM"
                        ),
                    fontSize = 48.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                val actualHour =
                    when {

                        !isPm && selectedHour == 12 -> 0

                        isPm && selectedHour != 12 ->
                            selectedHour + 12

                        else -> selectedHour
                    }

                Text(
                    text = getTimeRemaining(
                        actualHour,
                        selectedMinute
                    ),
                    color = Color(0xFF00E5FF)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))


        WheelTimePicker(
            selectedHour = selectedHour,
            selectedMinute = selectedMinute,
            onHourChange = {
                selectedHour = it
            },
            onMinuteChange = {
                selectedMinute = it
            }
        )

        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {

            Button(
                onClick = {
                    isPm = false
                },
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor =
                        if (!isPm)
                            Color(0xFF00E5FF)
                        else
                            Color.DarkGray
                )
            ) {
                Text(
                    "AM",
                    color = Color.White
                )
            }

            Spacer(
                modifier = Modifier.width(12.dp)
            )

            Button(
                onClick = {
                    isPm = true
                },
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor =
                        if (isPm)
                            Color(0xFF00E5FF)
                        else
                            Color.DarkGray
                )
            ) {
                Text(
                    "PM",
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Checkbox(
                checked = repeatDaily,
                onCheckedChange = {
                    repeatDaily = it
                }
            )

            Text(
                text = "Repeat Daily",
                color = Color.White


            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {

                val actualHour =
                    when {

                        !isPm && selectedHour == 12 -> 0

                        isPm && selectedHour != 12 ->
                            selectedHour + 12

                        else -> selectedHour
                    }

                val alarm = AlarmEntity(
                    hour = actualHour,
                    minute = selectedMinute,
                    repeat = repeatDaily
                )

                viewModel.addAlarm(alarm)

                alarmScheduler.scheduleAlarm(
                    actualHour,
                    selectedMinute,
                    repeatDaily
                )

                navController.popBackStack()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
        ) {
            Text(
                text = "CREATE ALARM",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun formatTime(
    hour: Int,
    minute: Int
): String {

    val amPm =
        if (hour >= 12) "PM" else "AM"

    val displayHour =
        when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }

    return String.format(
        "%02d:%02d %s",
        displayHour,
        minute,
        amPm
    )
}
private fun getTimeRemaining(
    hour: Int,
    minute: Int
): String {

    val now = java.util.Calendar.getInstance()

    val alarm = java.util.Calendar.getInstance().apply {
        set(
            java.util.Calendar.HOUR_OF_DAY,
            hour
        )
        set(
            java.util.Calendar.MINUTE,
            minute
        )
        set(
            java.util.Calendar.SECOND,
            0
        )

        if (before(now)) {
            add(
                java.util.Calendar.DAY_OF_YEAR,
                1
            )
        }
    }

    val diff =
        alarm.timeInMillis -
                now.timeInMillis

    val hours =
        diff / (1000 * 60 * 60)

    val minutes =
        (diff / (1000 * 60)) % 60

    return "Alarm in ${hours}h ${minutes}m"
}