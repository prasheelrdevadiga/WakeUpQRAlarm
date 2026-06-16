package com.prasheel.wakeupqralarm.ui.screens
import com.prasheel.wakeupqralarm.alarm.AlarmState
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.prasheel.wakeupqralarm.qr.QrScannerScreen
import com.prasheel.wakeupqralarm.qr.QrStorage
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
@Composable
fun RegisterQrScreen() {

    val context = LocalContext.current
    if (AlarmState.isAlarmRunning) {

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {

            Text(
                text = "QR registration disabled while alarm is active"
            )
        }

        return
    }

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var showScanner by remember {
        mutableStateOf(false)
    }

    var qrList by remember {
        mutableStateOf(
            QrStorage.getQrs(context)
        )
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            hasPermission = granted
        }

    if (showScanner) {

        QrScannerScreen(
            onQrScanned = {

                qrList =
                    QrStorage.getQrs(context)

                showScanner = false
            }
        )

        return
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
            .padding(20.dp)
    ) {

        Text(
            text = "QR SECURITY",
            color = Color(0xFF00E5FF),
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Manage Registered QR Codes",
            color = Color.White
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {

            items(qrList) { qr ->

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            Color(0xFF00E5FF),
                            RoundedCornerShape(16.dp)
                        )
                        .padding(16.dp),
                    horizontalArrangement =
                        Arrangement.SpaceBetween
                ) {

                    Text(
                        text = qr.take(20),
                        color = Color.White
                    )

                    Button(
                        onClick = {

                            QrStorage.deleteQr(
                                context,
                                qr
                            )

                            qrList =
                                QrStorage.getQrs(
                                    context
                                )
                        }
                    ) {
                        Text("Delete")
                    }
                }

                Spacer(
                    modifier = Modifier.height(8.dp)
                )
            }
        }

        if (!hasPermission) {

            Button(
                onClick = {

                    permissionLauncher.launch(
                        Manifest.permission.CAMERA
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Grant Camera Permission"
                )
            }

        } else {

            Button(
                onClick = {
                    showScanner = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(
                    text = "SCAN NEW QR",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}