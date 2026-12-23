package com.example.getchoasap.motion

sealed interface MotionState {
    data class Measuring(val progress: Float) : MotionState
    data class Unavailable(val reason: UnavailableReason) : MotionState
}

enum class UnavailableReason { NO_PERMISSION, NO_FRONT_CAMERA, CAMERA_FAILED, DETECTION_FAILING }
