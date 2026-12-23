package com.example.getchoasap.ringing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.getchoasap.challenge.ChallengeState
import com.example.getchoasap.challenge.UnavailableReason
import com.example.getchoasap.theme.GetchoasapTheme

@Composable
fun ChallengeScreen(
    started: Boolean,
    motion: ChallengeState,
    secondsUntilStop: Int,
    onStartChallenge: () -> Unit,
    onStop: () -> Unit,
    motionCheck: @Composable (Modifier) -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.safeDrawingPadding().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Getcho ASAP!", style = MaterialTheme.typography.headlineMedium)
            if (started) {
                MotionStatus(motion)
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    motionCheck(Modifier.fillMaxSize())
                }
                OutlinedButton(
                    onClick = onStop,
                    enabled = secondsUntilStop == 0,
                    colors = ButtonDefaults.outlinedButtonColors(
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (secondsUntilStop == 0) "Stop" else "Stop in $secondsUntilStop s")
                }
            } else {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Button(onClick = onStartChallenge) { Text("Start challenge") }
                }
            }
        }
    }
}

@Composable
private fun MotionStatus(motion: ChallengeState) {
    when (motion) {
        is ChallengeState.Measuring -> LinearProgressIndicator(
            progress = { motion.progress },
            modifier = Modifier.fillMaxWidth()
        )
        is ChallengeState.Unavailable -> Text(messageFor(motion.reason))
    }
}

private fun messageFor(reason: UnavailableReason): String {
    val problem = when (reason) {
        UnavailableReason.NO_PERMISSION -> "Camera permission is off."
        UnavailableReason.NO_FRONT_CAMERA -> "No front camera found."
        UnavailableReason.CAMERA_FAILED -> "The camera can't start."
        UnavailableReason.DETECTION_FAILING -> "Movement detection isn't working."
    }
    return "$problem You can stop the alarm after the wait."
}

@Preview
@Composable
private fun BeforeStartPreview() {
    GetchoasapTheme {
        ChallengeScreen(false, ChallengeState.Measuring(0f), 30, {}, {}, {})
    }
}

@Preview
@Composable
private fun DuringChallengePreview() {
    GetchoasapTheme {
        ChallengeScreen(true, ChallengeState.Measuring(0.4f), 18, {}, {}, {})
    }
}
