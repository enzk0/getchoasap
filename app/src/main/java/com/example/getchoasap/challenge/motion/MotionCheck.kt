package com.example.getchoasap.challenge.motion

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import androidx.camera.compose.CameraXViewfinder
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceRequest
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.getchoasap.challenge.ChallengeState
import com.example.getchoasap.challenge.UnavailableReason
import java.util.concurrent.Executors
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest

private const val NO_FRAMES_MS = 8_000L

@Composable
fun MotionCheck(modifier: Modifier = Modifier, onState: (ChallengeState) -> Unit) {
    val context = LocalContext.current
    val hasPermission = remember {
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    }
    if (hasPermission) {
        CameraMotionCheck(modifier, onState)
    } else {
        LaunchedEffect(Unit) {
            onState(ChallengeState.Unavailable(UnavailableReason.NO_PERMISSION))
        }
    }
}

@Composable
private fun CameraMotionCheck(modifier: Modifier, onState: (ChallengeState) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var surfaceRequest by remember { mutableStateOf<SurfaceRequest?>(null) }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val currentOnState by rememberUpdatedState(onState)
    val reports = remember { MutableStateFlow(0) }
    val poseAnalyzer = remember {
        PoseAnalyzer { state ->
            reports.value++
            currentOnState(state)
        }
    }
    val analysis = remember {
        ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
    }

    DisposableEffect(Unit) {
        analysis.setAnalyzer(analysisExecutor, poseAnalyzer)
        onDispose {
            analysis.clearAnalyzer()
            analysisExecutor.shutdown()
            poseAnalyzer.close()
        }
    }

    LaunchedEffect(lifecycleOwner) {
        try {
            val cameraProvider = ProcessCameraProvider.awaitInstance(context)
            val preview = Preview.Builder().build()
            preview.setSurfaceProvider { request -> surfaceRequest = request }
            val camera = CameraSelector.DEFAULT_FRONT_CAMERA
            if (cameraProvider.hasCamera(camera)) {
                try {
                    cameraProvider.bindToLifecycle(lifecycleOwner, camera, preview, analysis)
                    lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                        reports.collectLatest {
                            delay(NO_FRAMES_MS)
                            currentOnState(ChallengeState.Unavailable(UnavailableReason.NO_FRAMES))
                        }
                    }
                } finally {
                    cameraProvider.unbind(preview, analysis)
                }
            } else {
                currentOnState(ChallengeState.Unavailable(UnavailableReason.NO_FRONT_CAMERA))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Camera", "the camera can't start", e)
            currentOnState(ChallengeState.Unavailable(UnavailableReason.CAMERA_FAILED))
        }
    }

    surfaceRequest?.let { request ->
        CameraXViewfinder(surfaceRequest = request, modifier = modifier)
    }
}
