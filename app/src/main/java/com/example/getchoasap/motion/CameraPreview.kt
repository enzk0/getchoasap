package com.example.getchoasap.motion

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
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.util.concurrent.Executors

@Composable
fun CameraPreview(modifier: Modifier = Modifier, onProgress: (Float) -> Unit = {}) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var surfaceRequest by remember { mutableStateOf<SurfaceRequest?>(null) }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val currentOnProgress by rememberUpdatedState(onProgress)
    val poseAnalyzer = remember { PoseAnalyzer { progress -> currentOnProgress(progress) } }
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
        val cameraProvider = ProcessCameraProvider.awaitInstance(context)
        val preview = Preview.Builder().build()
        preview.setSurfaceProvider { request -> surfaceRequest = request }
        val camera = CameraSelector.DEFAULT_FRONT_CAMERA
        if (cameraProvider.hasCamera(camera)) {
            cameraProvider.bindToLifecycle(lifecycleOwner, camera, preview, analysis)
        }
    }

    surfaceRequest?.let { request ->
        CameraXViewfinder(surfaceRequest = request, modifier = modifier)
    }
}
