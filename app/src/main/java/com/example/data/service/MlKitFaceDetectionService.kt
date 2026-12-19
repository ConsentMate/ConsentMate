package com.example.data.service

import android.graphics.Bitmap
import com.example.domain.model.FaceDetectionResult
import com.example.domain.model.NormalizedFaceBox
import com.example.domain.repository.FaceDetectionService
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Strictly on-device ML Kit face detector.
 * Detects face presence and count only — never represents facial identity or age verification.
 */
class MlKitFaceDetectionService : FaceDetectionService {

    private val detector by lazy {
        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
            .setMinFaceSize(0.10f)
            .build()
        FaceDetection.getClient(options)
    }

    override suspend fun detectFaces(bitmap: Bitmap): Result<FaceDetectionResult> =
        suspendCancellableCoroutine { continuation ->
            val width = bitmap.width.coerceAtLeast(1).toFloat()
            val height = bitmap.height.coerceAtLeast(1).toFloat()
            val inputImage = InputImage.fromBitmap(bitmap, 0)

            detector.process(inputImage)
                .addOnSuccessListener { faces ->
                    val boxes = faces.map { face ->
                        val rect = face.boundingBox
                        NormalizedFaceBox(
                            left = (rect.left / width).coerceIn(0f, 1f),
                            top = (rect.top / height).coerceIn(0f, 1f),
                            right = (rect.right / width).coerceIn(0f, 1f),
                            bottom = (rect.bottom / height).coerceIn(0f, 1f)
                        )
                    }
                    if (continuation.isActive) {
                        continuation.resume(
                            Result.success(
                                FaceDetectionResult(
                                    faceCount = faces.size,
                                    boundingBoxes = boxes
                                )
                            )
                        )
                    }
                }
                .addOnFailureListener { error ->
                    if (continuation.isActive) {
                        continuation.resume(Result.failure(error))
                    }
                }
        }
}
