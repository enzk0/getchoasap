package com.example.getchoasap.ringing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.getchoasap.challenge.math.MathPanel
import com.example.getchoasap.challenge.math.MathProgress
import com.example.getchoasap.challenge.math.Question
import com.example.getchoasap.theme.GetchoasapTheme

@Composable
fun ChallengeScreen(
    started: Boolean,
    secondsUntilStop: Int,
    snoozesLeft: Int,
    onStartChallenge: () -> Unit,
    onSnooze: () -> Unit,
    onSwitchChallenge: () -> Unit,
    onStop: () -> Unit,
    challenge: @Composable (Modifier) -> Unit
) {
    val main: @Composable (Modifier) -> Unit = { modifier ->
        if (started) {
            challenge(modifier)
        } else {
            Box(modifier = modifier, contentAlignment = Alignment.Center) {
                Button(onClick = onStartChallenge) { Text("Start challenge") }
            }
        }
    }
    val buttons: @Composable () -> Unit = {
        if (started) TextButton(onClick = onSwitchChallenge) { Text("Do a different challenge") }
        if (snoozesLeft > 0) {
            OutlinedButton(onClick = onSnooze, modifier = Modifier.fillMaxWidth()) {
                Text("Snooze ($snoozesLeft left)")
            }
        }
        if (started) StopButton(secondsUntilStop, onStop)
    }
    Surface(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.safeDrawingPadding().padding(24.dp)) {
            if (maxWidth > maxHeight) {
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    main(Modifier.weight(1f).fillMaxHeight())
                    Column(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Title()
                        buttons()
                    }
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Title()
                    main(Modifier.weight(1f).fillMaxWidth())
                    buttons()
                }
            }
        }
    }
}

@Composable
private fun Title() {
    Text("Getcho ASAP!", style = MaterialTheme.typography.headlineMedium)
}

@Composable
private fun StopButton(secondsUntilStop: Int, onStop: () -> Unit) {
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
}

@Preview
@Composable
private fun BeforeStartPreview() {
    GetchoasapTheme {
        ChallengeScreen(false, 30, 2, {}, {}, {}, {}, {})
    }
}

@Preview
@Composable
private fun MathPreview() {
    GetchoasapTheme {
        ChallengeScreen(true, 18, 1, {}, {}, {}, {}) { modifier ->
            MathPanel(MathProgress(Question("7 × 8", 56), correct = 1), {}, modifier)
        }
    }
}
