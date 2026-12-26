package com.example.getchoasap.challenge.motion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.getchoasap.challenge.ChallengeState
import com.example.getchoasap.challenge.UnavailableReason

@Composable
fun MotionPanel(onState: (ChallengeState) -> Unit, modifier: Modifier = Modifier) {
    var motion by remember { mutableStateOf<ChallengeState>(ChallengeState.Measuring(0f)) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        when (val state = motion) {
            is ChallengeState.Measuring -> LinearProgressIndicator(
                progress = { state.progress },
                modifier = Modifier.fillMaxWidth()
            )
            is ChallengeState.Unavailable -> Text(messageFor(state.reason))
        }
        MotionCheck(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            onState = { state ->
                motion = state
                onState(state)
            }
        )
    }
}

private fun messageFor(reason: UnavailableReason): String {
    val problem = when (reason) {
        UnavailableReason.NO_PERMISSION -> "Camera permission is off."
        UnavailableReason.NO_FRONT_CAMERA -> "No front camera found."
        UnavailableReason.CAMERA_FAILED -> "The camera can't start."
        UnavailableReason.NO_FRAMES -> "The camera shows nothing."
        UnavailableReason.DETECTION_FAILING -> "Movement detection isn't working."
    }
    return "$problem Do a different challenge to keep your streak."
}
