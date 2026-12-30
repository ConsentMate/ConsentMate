package com.example.ui.screens

import com.example.ui.util.localizedUiTextForLocale
import com.example.ui.util.localizedUiText
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.activity.compose.BackHandler
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.FlipCameraAndroid
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.domain.model.ApprovalDecision
import com.example.domain.model.JointSelfiePhase
import com.example.domain.model.JointSelfieState
import com.example.ui.components.AccessibleErrorBanner
import com.example.ui.components.ConsentMateCard
import com.example.ui.components.ConsentMatePrimaryButton
import com.example.ui.components.ConsentMateSecondaryButton
import com.example.ui.components.ConsentMateTopBar
import com.example.ui.components.OnboardingStepBar
import com.example.ui.components.StatusPill
import com.example.ui.components.focusHighlight
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalConsentMateColors
import com.example.ui.util.LocaleFormatters
import java.io.ByteArrayOutputStream

@Composable
fun JointSelfieScreen(
    selfieState: JointSelfieState,
    partnerName: String,
    onProcessCapturedSelfie: (Bitmap, ByteArray) -> Unit,
    onLoadDecryptedBitmap: suspend () -> Bitmap?,
    onApproveLocalSelfie: () -> Unit,
    onRejectLocalSelfie: () -> Unit,
    onRetakeSelfie: () -> Unit,
    onCloseSession: () -> Unit,
    onNavigateBack: () -> Unit,
    onUnlockWorkspace: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val ext = LocalConsentMateColors.current
    val language = LocalAppLanguage.current
    val localize: (String) -> String = { localizedUiTextForLocale(it, language.localeCode) }

    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_FRONT) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var decryptedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val showLiveCamera = selfieState.phase == JointSelfiePhase.CAMERA_READY ||
        selfieState.phase == JointSelfiePhase.FACE_CHECK_FAILED ||
        selfieState.phase == JointSelfiePhase.PROCESSING_CAPTURE

    LaunchedEffect(selfieState.encryptedFilePath, selfieState.phase) {
        decryptedBitmap = if (selfieState.encryptedFilePath != null) {
            onLoadDecryptedBitmap()
        } else {
            null
        }
    }

    BackHandler(enabled = selfieState.phase == JointSelfiePhase.REJECTED) {
        // Rejection requires choosing strictly one of two actions: Capture a New Selfie or Close Session.
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        ConsentMateTopBar(
            title = stringResource(R.string.selfie_title),
            subtitle = stringResource(R.string.selfie_subtitle),
            onNavigateBack = if (selfieState.phase == JointSelfiePhase.REJECTED) null else onNavigateBack,
            trailingAction = {
                if (showLiveCamera) {
                    IconButton(
                        onClick = {
                            lensFacing = if (lensFacing == CameraSelector.LENS_FACING_FRONT) {
                                CameraSelector.LENS_FACING_BACK
                            } else {
                                CameraSelector.LENS_FACING_FRONT
                            }
                        },
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .focusHighlight(CircleShape)
                            .testTag("selfie_flip_camera_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FlipCameraAndroid,
                            contentDescription = stringResource(R.string.selfie_cd_flip)
                        )
                    }
                }
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OnboardingStepBar(
                currentStep = 5,
                totalSteps = 5,
                stepLabel = stringResource(R.string.selfie_step_label)
            )

            // Access-Control & Legal Scope Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.selfie_notice),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            if (selfieState.phase == JointSelfiePhase.REJECTED) {
                // STRICT REJECTION GATE: Exactly two next actions only!
                ConsentMateCard(
                    borderColor = MaterialTheme.colorScheme.error
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = stringResource(R.string.selfie_rejected_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = localizedUiText(selfieState.statusMessage),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )

                        ConsentMatePrimaryButton(
                            text = stringResource(R.string.selfie_retake_btn),
                            onClick = onRetakeSelfie,
                            icon = Icons.Rounded.Replay,
                            testTag = "selfie_rejected_retake_button"
                        )

                        ConsentMateSecondaryButton(
                            text = stringResource(R.string.selfie_close_btn),
                            onClick = onCloseSession,
                            icon = Icons.Rounded.Close,
                            testTag = "selfie_rejected_close_button"
                        )
                    }
                }
            } else {
                // Live CameraX Viewfinder OR Decrypted Captured Selfie Display
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.9f),
                    shape = MaterialTheme.shapes.extraLarge,
                    border = BorderStroke(
                        1.5.dp,
                        when (selfieState.phase) {
                            JointSelfiePhase.APPROVED_BY_BOTH -> ext.success
                            JointSelfiePhase.FACE_CHECK_FAILED -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.outline
                        }
                    ),
                    color = ext.heroStart
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (showLiveCamera) {
                            CameraXPreviewPane(
                                lensFacing = lensFacing,
                                lifecycleOwner = lifecycleOwner,
                                onImageCaptureReady = { capture -> imageCapture = capture },
                                onCameraError = { err -> cameraError = err }
                            )

                            if (cameraError != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(ext.heroStart.copy(alpha = 0.92f))
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = localize(cameraError ?: "Camera unavailable."),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            if (selfieState.phase == JointSelfiePhase.PROCESSING_CAPTURE) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.55f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        CircularProgressIndicator(color = Color.White)
                                        Text(text = localize("Running on-device face detection..."),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        } else {
                            val bmp = decryptedBitmap
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = localize("Session joint selfie for independent review"),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                val boxColor = ext.goldAccent
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    selfieState.faceBoxes.forEach { box ->
                                        drawRect(
                                            color = boxColor,
                                            topLeft = Offset(box.left * size.width, box.top * size.height),
                                            size = Size(
                                                (box.right - box.left) * size.width,
                                                (box.bottom - box.top) * size.height
                                            ),
                                            style = Stroke(width = 2.5.dp.toPx())
                                        )
                                    }
                                }
                            } else {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = Color.White)
                                }
                            }
                        }
                    }
                }

                cameraError?.let { err ->
                    AccessibleErrorBanner(message = err)
                }

                // Status & Face Detection Feedback Card
                ConsentMateCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FaceRetouchingNatural,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(text = localizedUiText("Partner: $partnerName"),
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.semantics { heading() }
                                )
                            }
                            if (selfieState.detectedFaceCount > 0) {
                                StatusPill(
                                    label = when (language.localeCode) {
                                        "hi-IN" -> "${LocaleFormatters.formatInteger(selfieState.detectedFaceCount, language)} चेहरे पहचाने गए"
                                        "kn-IN" -> "${LocaleFormatters.formatInteger(selfieState.detectedFaceCount, language)} ಮುಖಗಳು ಪತ್ತೆಯಾಗಿವೆ"
                                        else -> "${LocaleFormatters.formatInteger(selfieState.detectedFaceCount, language)} Faces Detected"
                                    },
                                    containerColor = if (selfieState.detectedFaceCount >= 2) {
                                        ext.successContainer
                                    } else {
                                        MaterialTheme.colorScheme.errorContainer
                                    },
                                    contentColor = if (selfieState.detectedFaceCount >= 2) {
                                        ext.success
                                    } else {
                                        MaterialTheme.colorScheme.error
                                    }
                                )
                            }
                        }

                        if (selfieState.phase == JointSelfiePhase.FACE_CHECK_FAILED) {
                            AccessibleErrorBanner(message = localizedUiText(selfieState.statusMessage))
                        } else {
                            Text(
                                text = localizedUiText(selfieState.statusMessage),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (selfieState.transferStatusMessage.isNotBlank()) {
                            Text(
                                text = localizedUiText(selfieState.transferStatusMessage),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                if (showLiveCamera) {
                    ConsentMateSecondaryButton(
                        text = stringResource(R.string.selfie_capture_btn),
                        enabled = imageCapture != null &&
                            selfieState.phase != JointSelfiePhase.PROCESSING_CAPTURE,
                        onClick = {
                            val capture = imageCapture ?: return@ConsentMateSecondaryButton
                            val mainExecutor = ContextCompat.getMainExecutor(context)
                            capture.takePicture(
                                mainExecutor,
                                object : ImageCapture.OnImageCapturedCallback() {
                                    override fun onCaptureSuccess(image: ImageProxy) {
                                        val result = imageProxyToUprightBitmapAndJpeg(image)
                                        image.close()
                                        if (result != null) {
                                            onProcessCapturedSelfie(result.first, result.second)
                                        } else {
                                            cameraError = localize("Unable to decode captured camera frame.")
                                        }
                                    }

                                    override fun onError(exception: ImageCaptureException) {
                                        cameraError = localize(exception.message ?: "Camera capture failed.")
                                    }
                                }
                            )
                        },
                        icon = Icons.Rounded.CameraAlt,
                        testTag = "selfie_capture_button"
                    )
                } else {
                    // Dual Independent Approval Panel
                    ConsentMateCard {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = stringResource(R.string.selfie_approval_heading),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.semantics { heading() }
                            )
                            selfieState.imageSha256?.let { sha ->
                                Text(text = localizedUiText("Bound Image SHA-256: ${sha.take(24).uppercase()}..."),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DecisionBadgeColumn(
                                    label = stringResource(R.string.selfie_this_phone),
                                    decision = selfieState.localDecision,
                                    modifier = Modifier.weight(1f)
                                )
                                DecisionBadgeColumn(
                                    label = stringResource(R.string.selfie_partner_phone),
                                    decision = selfieState.partnerDecision,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            if (selfieState.localDecision == ApprovalDecision.PENDING) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onRejectLocalSelfie,
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .focusHighlight(RoundedCornerShape(24.dp))
                                            .semantics(mergeDescendants = true) {}
                                            .testTag("selfie_reject_button"),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = MaterialTheme.colorScheme.error
                                        ),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = null)
                                        Spacer(modifier = Modifier.size(6.dp))
                                        Text(stringResource(R.string.selfie_reject_btn))
                                    }

                                    Button(
                                        onClick = onApproveLocalSelfie,
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .focusHighlight(RoundedCornerShape(24.dp))
                                            .semantics(mergeDescendants = true) {}
                                            .testTag("selfie_approve_button")
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                                        Spacer(modifier = Modifier.size(6.dp))
                                        Text(stringResource(R.string.selfie_approve_btn))
                                    }
                                }
                            } else {
                                OutlinedButton(
                                    onClick = onRejectLocalSelfie,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .focusHighlight(RoundedCornerShape(24.dp))
                                        .testTag("selfie_withdraw_approval_button"),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.error
                                    )
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = null)
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(stringResource(R.string.selfie_withdraw_btn))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }

        if (selfieState.phase != JointSelfiePhase.REJECTED) {
            Surface(
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    ConsentMatePrimaryButton(
                        text = stringResource(
                            if (selfieState.isAccessUnlocked) R.string.selfie_continue_ready else R.string.selfie_continue_locked
                        ),
                        enabled = selfieState.isAccessUnlocked,
                        onClick = onUnlockWorkspace,
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        testTag = "selfie_continue_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun DecisionBadgeColumn(
    label: String,
    decision: ApprovalDecision,
    modifier: Modifier = Modifier
) {
    val ext = LocalConsentMateColors.current
    val (text, bg, fg) = when (decision) {
        ApprovalDecision.PENDING -> Triple(localizedUiText("Pending"), MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.colorScheme.onSurfaceVariant)
        ApprovalDecision.APPROVED -> Triple(localizedUiText("Approved"), ext.successContainer, ext.success)
        ApprovalDecision.REJECTED -> Triple(localizedUiText("Rejected"), MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.error)
    }
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        StatusPill(label = text, containerColor = bg, contentColor = fg)
    }
}

@Composable
private fun CameraXPreviewPane(
    lensFacing: Int,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    onImageCaptureReady: (ImageCapture) -> Unit,
    onCameraError: (String) -> Unit
) {
    val context = LocalContext.current
    val previewView = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    DisposableEffect(lensFacing, lifecycleOwner) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)

        val listener = Runnable {
            runCatching {
                val cameraProvider = providerFuture.get()
                val preferredSelector = CameraSelector.Builder()
                    .requireLensFacing(lensFacing)
                    .build()
                val selector = when {
                    cameraProvider.hasCamera(preferredSelector) -> preferredSelector
                    cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) -> CameraSelector.DEFAULT_BACK_CAMERA
                    cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) -> CameraSelector.DEFAULT_FRONT_CAMERA
                    else -> throw IllegalStateException("No camera hardware available on this device.")
                }

                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val capture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .build()

                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview, capture)
                onImageCaptureReady(capture)
            }.onFailure { err ->
                onCameraError(err.message ?: "Unable to bind device camera.")
            }
        }

        providerFuture.addListener(listener, executor)
        onDispose {
            runCatching {
                if (providerFuture.isDone) {
                    providerFuture.get().unbindAll()
                }
            }
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = Modifier.fillMaxSize()
    )
}

private fun imageProxyToUprightBitmapAndJpeg(image: ImageProxy): Pair<Bitmap, ByteArray>? {
    val buffer = image.planes.firstOrNull()?.buffer ?: return null
    val rawBytes = ByteArray(buffer.remaining())
    buffer.get(rawBytes)
    val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size) ?: return null

    val rotation = image.imageInfo.rotationDegrees
    val upright = if (rotation != 0) {
        val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
        Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
    } else {
        decoded
    }

    val maxDim = 960
    val scaled = if (upright.width > maxDim || upright.height > maxDim) {
        val ratio = minOf(maxDim.toFloat() / upright.width, maxDim.toFloat() / upright.height)
        Bitmap.createScaledBitmap(
            upright,
            (upright.width * ratio).toInt().coerceAtLeast(1),
            (upright.height * ratio).toInt().coerceAtLeast(1),
            true
        )
    } else {
        upright
    }

    val out = ByteArrayOutputStream()
    scaled.compress(Bitmap.CompressFormat.JPEG, 82, out)
    return scaled to out.toByteArray()
}
