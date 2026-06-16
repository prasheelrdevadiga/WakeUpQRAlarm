package com.prasheel.wakeupqralarm.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.prasheel.wakeupqralarm.qr.QrStorage
import com.prasheel.wakeupqralarm.viewmodel.AlarmViewModel
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.*

@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: AlarmViewModel
) {

    val alarms by viewModel.alarms.collectAsState()
    val context = LocalContext.current
    val savedQrs = QrStorage.getQrs(context)

    val infiniteTransition =
        rememberInfiniteTransition(label = "")

    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = ""
    )

    Box(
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
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {

            Text(
                text = "WAKEUP",
                fontSize = 40.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF00E5FF).copy(alpha = glowAlpha)
            )

            Text(
                text = "QR ALARM",
                fontSize = 18.sp,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        Color(0xFF00E5FF),
                        RoundedCornerShape(24.dp)
                    ),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.08f)
                )
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = null,
                        tint = Color(0xFF00E5FF),
                        modifier = Modifier.size(48.dp)
                    )

                    Spacer(
                        modifier = Modifier.width(16.dp)
                    )

                    Column {

                        Text(
                            text = "QR Security Enabled",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "${savedQrs.size} QR Registered",
                            color = Color.Gray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    navController.navigate("add_alarm")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF00E5FF)
                )
            ) {
                Text(
                    "ADD ALARM",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    navController.navigate("register_qr")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF7B61FF)
                )
            ) {
                Text(
                    "REGISTER QR",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "ACTIVE ALARMS",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (alarms.isEmpty()) {

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            Color(0xFF00E5FF),
                            RoundedCornerShape(20.dp)
                        ),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.08f)
                    )
                ) {

                    Text(
                        text = "No alarms created yet",
                        color = Color.Gray,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }

            LazyColumn {

                items(alarms) { alarm ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .border(
                                1.dp,
                                Color(0xFF00E5FF),
                                RoundedCornerShape(20.dp)
                            ),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White.copy(alpha = 0.08f)
                        )
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Column {

                                Text(
                                    text =
                                        formatAlarmTime(
                                            alarm.hour,
                                            alarm.minute
                                        ) +
                                                if (alarm.repeat)
                                                    " Daily"
                                                else
                                                    " Once",
                                    color = Color.White,
                                    fontSize = 18.sp
                                )

                                Text(
                                    text = getTimeRemaining(
                                        alarm.hour,
                                        alarm.minute
                                    ),
                                    color = Color.Gray,
                                    fontSize = 12.sp
                                )
                            }

                            Button(
                                onClick = {
                                    viewModel.deleteAlarm(alarm)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Red
                                )
                            ) {
                                Text("Delete")
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                navController.navigate("register_qr")
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            containerColor = Color(0xFF00E5FF)
        ) {
            Icon(
                imageVector = Icons.Default.QrCodeScanner,
                contentDescription = null,
                tint = Color.Black
            )
        }
    }

}
private fun formatAlarmTime(
    hour: Int,
    minute: Int
): String {

    val amPm =
        if (hour >= 12) "PM"
        else "AM"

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

    return "In ${hours}h ${minutes}m"
}
