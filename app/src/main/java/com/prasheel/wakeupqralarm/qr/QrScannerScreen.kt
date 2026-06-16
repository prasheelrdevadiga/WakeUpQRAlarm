package com.prasheel.wakeupqralarm.qr

import androidx.compose.ui.unit.dp
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.util.concurrent.Executors
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
@Composable
fun QrScannerScreen(
    onQrScanned: (String) -> Unit
) {

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var detectedQr by remember {
        mutableStateOf<String?>(null)
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        if (detectedQr == null) {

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
                            BarcodeAnalyzer { qrValue ->

                                if (detectedQr == null) {
                                    detectedQr = qrValue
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
                        Color.Black.copy(alpha = 0.35f)
                    )
            )

            val infiniteTransition =
                rememberInfiniteTransition(label = "")

            val scanPosition by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 220f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 2000
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = ""
            )

            Box(
                modifier = Modifier
                    .size(280.dp)
                    .align(Alignment.Center)
                    .border(
                        width = 3.dp,
                        color = Color(0xFF00E5FF),
                        shape = RoundedCornerShape(16.dp)
                    )
            ) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .offset(y = scanPosition.dp)
                        .background(
                            Color(0xFF00FF66)
                        )
                )
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .align(Alignment.TopStart)
                        .border(
                            4.dp,
                            Color(0xFF00E5FF)
                        )
                )

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .align(Alignment.TopEnd)
                        .border(
                            4.dp,
                            Color(0xFF00E5FF)
                        )
                )

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .align(Alignment.BottomStart)
                        .border(
                            4.dp,
                            Color(0xFF00E5FF)
                        )
                )

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .align(Alignment.BottomEnd)
                        .border(
                            4.dp,
                            Color(0xFF00E5FF)
                        )
                )
            }

            Text(
                text = "ALIGN QR INSIDE FRAME",
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 60.dp)
            )

        } else {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),

                horizontalAlignment =
                    Alignment.CenterHorizontally,

                verticalArrangement =
                    Arrangement.Center
            ) {

                Text(
                    text = "✓ QR Detected",
                    color = Color(0xFF00FF66),
                    style = MaterialTheme.typography.headlineMedium
                )

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Text(
                    text = detectedQr!!.take(40),
                    color = Color.White
                )

                Spacer(
                    modifier = Modifier.height(24.dp)
                )

                Button(
                    onClick = {

                        QrStorage.saveQr(
                            context,
                            detectedQr!!
                        )

                        onQrScanned(
                            detectedQr!!
                        )
                    }
                ) {
                    Text("Save QR")
                }

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                Button(
                    onClick = {
                        detectedQr = null
                    }
                ) {
                    Text("Scan Again")
                }
            }
        }
    }
}