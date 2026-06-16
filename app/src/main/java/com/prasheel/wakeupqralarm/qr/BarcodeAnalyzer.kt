package com.prasheel.wakeupqralarm.qr

import android.annotation.SuppressLint
import android.media.Image
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage

class BarcodeAnalyzer(
    private val onQrDetected: (String) -> Unit
) : ImageAnalysis.Analyzer {

    @SuppressLint("UnsafeOptInUsageError")
    override fun analyze(
        imageProxy: ImageProxy
    ) {

        val mediaImage: Image? =
            imageProxy.image

        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        val image = InputImage.fromMediaImage(
            mediaImage,
            imageProxy.imageInfo.rotationDegrees
        )

        val scanner =
            BarcodeScanning.getClient()

        scanner.process(image)
            .addOnSuccessListener { barcodes ->

                for (barcode in barcodes) {

                    val value =
                        barcode.rawValue

                    if (value != null) {

                        onQrDetected(value)

                        break
                    }
                }
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    }
}