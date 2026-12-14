package com.example.getchoasap

import android.os.SystemClock
import android.util.Log
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.PoseLandmark
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions

class PoseAnalyzer : ImageAnalysis.Analyzer {
    private val detector = PoseDetection.getClient(
        PoseDetectorOptions.Builder()
            .setDetectorMode(PoseDetectorOptions.STREAM_MODE)
            .build()
    )
    private var lastLogTime = 0L

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(image: ImageProxy) {
        val mediaImage = image.image
        if (mediaImage == null) {
            image.close()
            return
        }
        val input = InputImage.fromMediaImage(mediaImage, image.imageInfo.rotationDegrees)
        detector.process(input)
            .addOnSuccessListener { pose -> logPose(pose) }
            .addOnFailureListener { error -> Log.e("Pose", "detection failed", error) }
            .addOnCompleteListener { image.close() }
    }

    fun close() {
        detector.close()
    }

    private fun logPose(pose: Pose) {
        val now = SystemClock.elapsedRealtime()
        if (now - lastLogTime < 500) return
        lastLogTime = now

        if (pose.allPoseLandmarks.isEmpty()) {
            Log.d("Pose", "no person")
            return
        }
        val nose = describe(pose, PoseLandmark.NOSE)
        val leftWrist = describe(pose, PoseLandmark.LEFT_WRIST)
        val rightWrist = describe(pose, PoseLandmark.RIGHT_WRIST)
        Log.d("Pose", "nose $nose | left wrist $leftWrist | right wrist $rightWrist")
    }

    private fun describe(pose: Pose, type: Int): String {
        val landmark = pose.getPoseLandmark(type) ?: return "missing"
        val x = landmark.position.x.toInt()
        val y = landmark.position.y.toInt()
        val likelihood = "%.2f".format(landmark.inFrameLikelihood)
        return "($x, $y) $likelihood"
    }
}
