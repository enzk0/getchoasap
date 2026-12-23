package com.example.getchoasap.challenge.motion

import android.os.SystemClock
import android.util.Log
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.example.getchoasap.challenge.ChallengeState
import com.example.getchoasap.challenge.UnavailableReason
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.PoseLandmark
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions
import kotlin.math.max

class PoseAnalyzer(private val onState: (ChallengeState) -> Unit) : ImageAnalysis.Analyzer {
    private val detector = PoseDetection.getClient(
        PoseDetectorOptions.Builder()
            .setDetectorMode(PoseDetectorOptions.STREAM_MODE)
            .build()
    )
    private val motionDetector = MotionDetector()
    private val failureWatch = FailureWatch()
    private val trackedPoints = listOf(
        PoseLandmark.NOSE,
        PoseLandmark.LEFT_SHOULDER, PoseLandmark.RIGHT_SHOULDER,
        PoseLandmark.LEFT_ELBOW, PoseLandmark.RIGHT_ELBOW,
        PoseLandmark.LEFT_WRIST, PoseLandmark.RIGHT_WRIST
    )
    private var lastLogTime = 0L

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(image: ImageProxy) {
        val mediaImage = image.image
        if (mediaImage == null) {
            image.close()
            return
        }
        val frameSize = max(image.width, image.height).toFloat()
        val input = InputImage.fromMediaImage(mediaImage, image.imageInfo.rotationDegrees)
        detector.process(input)
            .addOnSuccessListener { pose -> onPose(pose, frameSize) }
            .addOnFailureListener { error -> onFailure(error) }
            .addOnCompleteListener { image.close() }
    }

    fun close() {
        detector.close()
    }

    private fun onFailure(error: Exception) {
        Log.e("Pose", "detection failed", error)
        if (failureWatch.failed(SystemClock.elapsedRealtime())) {
            onState(ChallengeState.Unavailable(UnavailableReason.DETECTION_FAILING))
        }
    }

    private fun onPose(pose: Pose, frameSize: Float) {
        val points = trackedPoints.mapNotNull { type ->
            val landmark = pose.getPoseLandmark(type)
            if (landmark == null || landmark.inFrameLikelihood < 0.8f) {
                null
            } else {
                type to BodyPoint(landmark.position.x / frameSize, landmark.position.y / frameSize)
            }
        }.toMap()
        val progress = motionDetector.update(points, SystemClock.elapsedRealtime())
        failureWatch.succeeded()
        onState(ChallengeState.Measuring(progress))

        val now = SystemClock.elapsedRealtime()
        if (now - lastLogTime < 500) return
        lastLogTime = now
        val move = "%.3f".format(motionDetector.lastMove)
        Log.d("Pose", "points seen ${points.size}, move $move, progress ${(progress * 100).toInt()}%")
    }
}
