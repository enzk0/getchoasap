package com.example.getchoasap.challenge

sealed interface ChallengeState {
    data class Measuring(val progress: Float) : ChallengeState
    data class Unavailable(val reason: UnavailableReason) : ChallengeState
}

enum class UnavailableReason { NO_PERMISSION, NO_FRONT_CAMERA, CAMERA_FAILED, NO_FRAMES, DETECTION_FAILING }
