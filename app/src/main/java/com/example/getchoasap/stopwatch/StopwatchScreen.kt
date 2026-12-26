package com.example.getchoasap.stopwatch

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.getchoasap.data.time.Lap
import com.example.getchoasap.data.time.Moment
import com.example.getchoasap.data.time.PausableCount
import com.example.getchoasap.data.time.Stopwatch
import com.example.getchoasap.theme.GetchoasapTheme

private const val DIGIT_WIDTH = 0.74f
private const val SEPARATOR_WIDTH = 0.32f

@Composable
fun StopwatchScreen(
    stopwatch: Stopwatch,
    now: () -> Moment,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onLap: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        RunningTime(stopwatch, now, Modifier.padding(vertical = 24.dp))
        LazyColumn(modifier = Modifier.weight(1f).widthIn(max = 420.dp)) {
            items(stopwatch.laps.asReversed(), key = { it.number }) { lap -> LapRow(lap) }
        }
        StopwatchButtons(
            stopwatch = stopwatch,
            onStart = onStart,
            onPause = onPause,
            onLap = onLap,
            onReset = onReset,
            modifier = Modifier.padding(vertical = 16.dp)
        )
    }
}

@Composable
private fun RunningTime(stopwatch: Stopwatch, now: () -> Moment, modifier: Modifier = Modifier) {
    var moment by remember(stopwatch) { mutableStateOf(now()) }

    LaunchedEffect(stopwatch) {
        while (stopwatch.isRunning) {
            withFrameMillis { moment = now() }
        }
    }
    SteadyText(stopwatchTextOf(stopwatch.elapsed(moment)), modifier)
}

@Composable
private fun SteadyText(text: String, modifier: Modifier = Modifier) {
    val widthInEms = text.sumOf { char -> widthOf(char).toDouble() }.toFloat()
    BoxWithConstraints(
        modifier = modifier
            .widthIn(max = 420.dp)
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = text.substringBefore('.') },
        contentAlignment = Alignment.Center
    ) {
        val em = maxWidth / widthInEms
        val fontSize = with(LocalDensity.current) { em.toSp() }
        Row {
            for (char in text) {
                Text(
                    text = char.toString(),
                    fontSize = fontSize,
                    lineHeight = fontSize * 1.2f,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    softWrap = false,
                    modifier = Modifier.width(em * widthOf(char))
                )
            }
        }
    }
}

private fun widthOf(char: Char): Float = if (char.isDigit()) DIGIT_WIDTH else SEPARATOR_WIDTH

@Composable
private fun LapRow(lap: Lap) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        val style = MaterialTheme.typography.bodyLarge
        Text("Lap ${lap.number}", style = style)
        Text(stopwatchTextOf(lap.lengthMs), style = style)
        Text(stopwatchTextOf(lap.endedAtMs), style = style, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun StopwatchButtons(
    stopwatch: Stopwatch,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onLap: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.widthIn(max = 420.dp).fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        val buttonModifier = Modifier.weight(1f)
        if (stopwatch.isRunning) {
            OutlinedButton(onClick = onLap, modifier = buttonModifier) { Text("Lap") }
            Button(onClick = onPause, modifier = buttonModifier) { Text("Pause") }
        } else {
            OutlinedButton(onClick = onReset, enabled = stopwatch != Stopwatch(), modifier = buttonModifier) {
                Text("Reset")
            }
            Button(onClick = onStart, modifier = buttonModifier) { Text("Start") }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StopwatchScreenPreview() {
    GetchoasapTheme {
        StopwatchScreen(
            stopwatch = Stopwatch(count = PausableCount(125_470), lapEnds = listOf(61_230, 118_900)),
            now = { Moment(0, 0, 0) },
            onStart = {},
            onPause = {},
            onLap = {},
            onReset = {}
        )
    }
}
