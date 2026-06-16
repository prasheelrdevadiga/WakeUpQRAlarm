package com.prasheel.wakeupqralarm.qr

import android.os.VibrationEffect
import android.os.Vibrator
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.util.concurrent.Executors
import kotlinx.coroutines.delay
import android.os.Handler
import android.os.Looper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults


@Composable
fun AlarmQrScannerScreen(
    onQrMatched: () -> Unit,
    onQrWrong: () -> Unit
) {

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val savedQrs = QrStorage.getQrs(context)

    var wrongQrMessage by remember {
        mutableStateOf(false)
    }
    var scannerPaused by remember {
        mutableStateOf(false)
    }
    var successMessage by remember {
        mutableStateOf(false)
    }


    val infiniteTransition =
        rememberInfiniteTransition(label = "")

    val scanPosition by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 240f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000),
            repeatMode = RepeatMode.Reverse
        ),
        label = ""
    )

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->

                val previewView =
                    PreviewView(ctx)

                val cameraProviderFuture =
                    ProcessCameraProvider.getInstance(ctx)

                cameraProviderFuture.addListener({

                    val cameraProvider =
                        cameraProviderFuture.get()

                    val preview =
                        androidx.camera.core.Preview.Builder()
                            .build()

                    preview.surfaceProvider =
                        previewView.surfaceProvider

                    val imageAnalysis =
                        ImageAnalysis.Builder()
                            .build()

                    imageAnalysis.setAnalyzer(
                        Executors.newSingleThreadExecutor(),
                        BarcodeAnalyzer { scannedQr ->

                            if (scannerPaused) {
                                return@BarcodeAnalyzer
                            }
                            if (
                                savedQrs.contains(
                                    scannedQr
                                )
                            ) {

                                val vibrator =
                                    context.getSystemService(
                                        Vibrator::class.java
                                    )

                                vibrator?.vibrate(
                                    VibrationEffect.createOneShot(
                                        300,
                                        VibrationEffect.DEFAULT_AMPLITUDE
                                    )
                                )
                                successMessage = true

                                android.os.Handler(
                                    android.os.Looper.getMainLooper()
                                ).postDelayed({

                                    onQrMatched()

                                }, 1000)

                            } else {

                                wrongQrMessage = true
                                scannerPaused = true

                                onQrWrong()
                            }
                        }
                    )

                    cameraProvider.unbindAll()

                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageAnalysis
                    )

                }, ContextCompat.getMainExecutor(ctx))

                previewView
            }
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (successMessage)
                        Color.Green.copy(alpha = 0.4f)
                    else
                        Color.Black.copy(alpha = 0.25f)
                )
        )

        Box(
            modifier = Modifier
                .size(280.dp)
                .align(Alignment.Center)
                .border(
                    width = 4.dp,
                    color = Color.Red,
                    shape = RoundedCornerShape(20.dp)
                )
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .offset(y = scanPosition.dp)
                    .background(Color.Red)
            )
        }

        Text(
            text = "SCAN REGISTERED QR TO STOP ALARM",
            color = Color.White,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 70.dp)
        )

        if (wrongQrMessage) {

            Text(
                text = "❌ Invalid QR - Alarm Continues",
                color = Color.Red,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 100.dp)
            )
        }
        if (wrongQrMessage) {

            Button(
                onClick = {
                    wrongQrMessage = false
                    scannerPaused = false
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 40.dp)
            ) {
                Text("SCAN AGAIN")
            }
        }
        if (successMessage) {

            Text(
                text = "✅ QR VERIFIED",
                color = Color.Green,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 60.dp)
            )
        }
    }
}