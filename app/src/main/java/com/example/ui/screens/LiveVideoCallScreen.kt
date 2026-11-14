package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.AegisViewModel
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun LiveVideoCallScreen(
    viewModel: AegisViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val isCallActive by viewModel.isLiveCallActive.collectAsStateWithLifecycle()
    val isMicRecording by viewModel.isLiveMicRecording.collectAsStateWithLifecycle()
    val useFrontCamera by viewModel.useFrontCamera.collectAsStateWithLifecycle()
    val isProcessing by viewModel.isLiveProcessing.collectAsStateWithLifecycle()
    val transcript by viewModel.liveCallTranscript.collectAsStateWithLifecycle()
    val e2eeTelemetry by viewModel.e2eeTelemetry.collectAsStateWithLifecycle()
    val activeDns by viewModel.activeDnsProvider.collectAsStateWithLifecycle()

    var hasCameraPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var hasAudioPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }
    var quickVoicePrompt by rememberSaveable { mutableStateOf("") }

    val permissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        hasCameraPerm = perms[Manifest.permission.CAMERA] == true || hasCameraPerm
        hasAudioPerm = perms[Manifest.permission.RECORD_AUDIO] == true || hasAudioPerm
        viewModel.toggleLiveCallActive(true)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .luxuryBackground()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Luxury Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "VIDEOLLAMADA KDF LIVE E2EE",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = GoldPure
                    )
                )
                Text(
                    text = "Túnel DNS: ${activeDns.name} (${activeDns.dotHostname}) • Cifrado AES-256",
                    style = MaterialTheme.typography.bodySmall,
                    color = ElectricViolet
                )
            }
            SkeuomorphicIconContainer(icon = Icons.Default.Videocam, size = 48.dp)
        }

        // Security Status Card
        LuxuryCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.VpnLock, contentDescription = null, tint = GoldPure)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${e2eeTelemetry.algorithm} • SAS: ${e2eeTelemetry.sasVerificationCode}",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldPure,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                TextButton(
                    onClick = { viewModel.rotateVideoCallE2eeKeys() },
                    modifier = Modifier.testTag("rotate_e2ee_keys_button")
                ) {
                    Text("Rotar E2EE/MAC", color = ElectricViolet, fontWeight = FontWeight.Bold)
                }
            }
            Text(
                text = "IP: ${e2eeTelemetry.maskedCallIp} • MAC: ${e2eeTelemetry.maskedCallMac} • Gen #${e2eeTelemetry.keyRotationGeneration}",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                color = AmethystLight
            )
        }

        // Tactical Viewport
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(ObsidianBlack)
                .border(translucentBimetallicBorder(2.dp), RoundedCornerShape(22.dp))
        ) {
            if (isCallActive && hasCameraPerm) {
                AndroidView(
                    factory = { ctx ->
                        PreviewView(ctx).apply {
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                            previewViewRef = this
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                    update = { previewView ->
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                        cameraProviderFuture.addListener({
                            try {
                                val provider = cameraProviderFuture.get()
                                val preview = Preview.Builder().build().also {
                                    it.surfaceProvider = previewView.surfaceProvider
                                }
                                val selector = if (useFrontCamera) {
                                    CameraSelector.DEFAULT_FRONT_CAMERA
                                } else {
                                    CameraSelector.DEFAULT_BACK_CAMERA
                                }
                                provider.unbindAll()
                                provider.bindToLifecycle(lifecycleOwner, selector, preview)
                            } catch (_: Exception) {}
                        }, ContextCompat.getMainExecutor(context))
                    }
                )
            }

            // Gold & Purple HUD
            Canvas(modifier = Modifier.fillMaxSize()) {
                val hudGold = GoldPure.copy(alpha = 0.45f)
                val hudViolet = ElectricViolet.copy(alpha = 0.35f)
                val center = Offset(size.width / 2f, size.height / 2f)
                val minDim = minOf(size.width, size.height)
                drawCircle(
                    color = hudGold,
                    radius = minDim * 0.32f,
                    center = center,
                    style = Stroke(width = 2f)
                )
                drawCircle(
                    color = hudViolet,
                    radius = minDim * 0.20f,
                    center = center,
                    style = Stroke(width = 1.5f)
                )
                val pad = 20.dp.toPx()
                val len = 32.dp.toPx()
                drawLine(hudGold, Offset(pad, pad), Offset(pad + len, pad), 3f)
                drawLine(hudGold, Offset(pad, pad), Offset(pad, pad + len), 3f)
                drawLine(hudGold, Offset(size.width - pad, pad), Offset(size.width - pad - len, pad), 3f)
                drawLine(hudGold, Offset(size.width - pad, pad), Offset(size.width - pad, pad + len), 3f)
                drawLine(hudGold, Offset(pad, size.height - pad), Offset(pad + len, size.height - pad), 3f)
                drawLine(hudGold, Offset(pad, size.height - pad), Offset(pad, size.height - pad - len), 3f)
                drawLine(hudGold, Offset(size.width - pad, size.height - pad), Offset(size.width - pad - len, size.height - pad), 3f)
                drawLine(hudGold, Offset(size.width - pad, size.height - pad), Offset(size.width - pad, size.height - pad - len), 3f)
            }

            if (!isCallActive) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.Videocam, contentDescription = null, tint = GoldPure, modifier = Modifier.size(52.dp))
                    Text(
                        text = "VIDEOLLAMADA IA E2EE LISTA",
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldPure,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Protegido por DNS Privado ${activeDns.name}",
                        style = MaterialTheme.typography.bodySmall,
                        color = AmethystLight
                    )
                }
            }

            // Controls Row
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isCallActive) {
                    BimetallicButton(
                        text = "INICIAR VIDEOLLAMADA IA",
                        onClick = {
                            if (hasCameraPerm && hasAudioPerm) {
                                viewModel.toggleLiveCallActive(true)
                            } else {
                                permissionsLauncher.launch(
                                    arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
                                )
                            }
                        },
                        icon = Icons.Default.Call,
                        modifier = Modifier.testTag("start_live_call_button")
                    )
                } else {
                    IconButton(
                        onClick = { viewModel.toggleCameraFacing() },
                        modifier = Modifier
                            .size(48.dp)
                            .background(DarkPurpleSurface.copy(alpha = 0.85f), CircleShape)
                            .border(translucentBimetallicBorder(1.dp), CircleShape)
                            .testTag("switch_camera_button")
                    ) {
                        Icon(Icons.Default.Cameraswitch, contentDescription = "Cambiar cámara", tint = GoldPure)
                    }

                    FloatingActionButton(
                        onClick = {
                            if (isMicRecording) {
                                viewModel.stopLiveCallVoiceAndSend(previewViewRef?.bitmap, quickVoicePrompt)
                                quickVoicePrompt = ""
                            } else {
                                if (hasAudioPerm) viewModel.startLiveCallVoiceCapture()
                                else permissionsLauncher.launch(arrayOf(Manifest.permission.RECORD_AUDIO))
                            }
                        },
                        containerColor = if (isMicRecording) CyberCoral else GoldPure,
                        contentColor = ObsidianBlack,
                        shape = CircleShape,
                        modifier = Modifier.testTag("live_talk_button")
                    ) {
                        Icon(if (isMicRecording) Icons.Default.Stop else Icons.Default.Mic, contentDescription = null)
                    }

                    IconButton(
                        onClick = { viewModel.toggleLiveCallActive(false) },
                        modifier = Modifier
                            .size(48.dp)
                            .background(CyberCoral, CircleShape)
                            .testTag("end_live_call_button")
                    ) {
                        Icon(Icons.Default.CallEnd, contentDescription = "Finalizar videollamada", tint = WhitePure)
                    }
                }
            }
        }

        // Transcript
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("live_transcript_list"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(transcript, key = { it.id }) { turn ->
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = turn.speaker.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldPure,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = turn.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AmethystLight
                    )
                }
            }
        }

        // Input Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = quickVoicePrompt,
                onValueChange = { quickVoicePrompt = it },
                placeholder = { Text("Pregunta en la videollamada (respuesta con voz IA)...", color = SilverDark) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("live_text_input"),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldPure,
                    unfocusedBorderColor = SilverLiquid.copy(alpha = 0.5f),
                    focusedTextColor = WhitePure,
                    unfocusedTextColor = AmethystLight
                )
            )
            IconButton(
                onClick = {
                    viewModel.stopLiveCallVoiceAndSend(previewViewRef?.bitmap, quickVoicePrompt)
                    quickVoicePrompt = ""
                },
                enabled = quickVoicePrompt.isNotBlank() && !isProcessing,
                modifier = Modifier
                    .size(52.dp)
                    .background(GoldPure, CircleShape)
                    .testTag("live_send_prompt_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar a videollamada Live", tint = ObsidianBlack)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                ProcessCameraProvider.getInstance(context).get().unbindAll()
            } catch (_: Exception) {}
        }
    }
}
