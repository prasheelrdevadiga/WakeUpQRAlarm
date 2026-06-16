package com.prasheel.wakeupqralarm.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun WheelTimePicker(
    selectedHour: Int,
    selectedMinute: Int,
    onHourChange: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {

        LazyColumn(
            modifier = Modifier.height(220.dp)
        ) {

            items((1..12).toList()) { hour ->

                Text(
                    text = String.format("%02d", hour),
                    fontSize = if (hour == selectedHour) 38.sp else 24.sp,
                    fontWeight = FontWeight.Bold,
                    color =
                        if (hour == selectedHour)
                            Color(0xFF00E5FF)
                        else
                            Color.Gray,
                    modifier = Modifier
                        .padding(10.dp)
                        .clickable {
                            onHourChange(hour)
                        }
                )
            }
        }

        Text(
            text = ":",
            color = Color.White,
            fontSize = 40.sp
        )

        LazyColumn(
            modifier = Modifier.height(220.dp)
        ) {

            items((0..59).toList()) { minute ->

                Text(
                    text = String.format("%02d", minute),
                    fontSize = if (minute == selectedMinute) 38.sp else 24.sp,
                    fontWeight = FontWeight.Bold,
                    color =
                        if (minute == selectedMinute)
                            Color(0xFF00E5FF)
                        else
                            Color.Gray,
                    modifier = Modifier
                        .padding(10.dp)
                        .clickable {
                            onMinuteChange(minute)
                        }
                )
            }
        }
    }
}