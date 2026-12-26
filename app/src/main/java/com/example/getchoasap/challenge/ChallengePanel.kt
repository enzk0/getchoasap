package com.example.getchoasap.challenge

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.getchoasap.challenge.math.MathPanel
import com.example.getchoasap.challenge.motion.MotionPanel
import com.example.getchoasap.data.alarm.ChallengeType

val ChallengeType.title: String
    get() = when (this) {
        ChallengeType.MOTION -> "Move"
        ChallengeType.MATH -> "Math"
    }

@Composable
fun ChallengePanel(
    type: ChallengeType,
    onState: (ChallengeType, ChallengeState) -> Unit,
    modifier: Modifier = Modifier
) {
    when (type) {
        ChallengeType.MOTION -> MotionPanel(onState = { state -> onState(ChallengeType.MOTION, state) }, modifier)
        ChallengeType.MATH -> MathPanel(onState = { state -> onState(ChallengeType.MATH, state) }, modifier)
    }
}
