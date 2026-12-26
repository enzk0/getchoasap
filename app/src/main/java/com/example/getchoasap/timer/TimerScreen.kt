package com.example.getchoasap.timer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.getchoasap.R
import com.example.getchoasap.data.time.Moment
import com.example.getchoasap.data.time.PausableCount
import com.example.getchoasap.data.time.Timer
import com.example.getchoasap.theme.GetchoasapTheme
import kotlinx.coroutines.delay

@Composable
fun TimerScreen(
    timers: List<Timer>,
    now: () -> Moment,
    onAdd: (lengthMs: Long, label: String?) -> Unit,
    onStart: (Timer) -> Unit,
    onPause: (Timer) -> Unit,
    onReset: (Timer) -> Unit,
    onDelete: (Timer) -> Unit,
    modifier: Modifier = Modifier
) {
    var adding by rememberSaveable { mutableStateOf(false) }
    if (adding) {
        NewTimerDialog(
            onStart = { lengthMs, label ->
                adding = false
                onAdd(lengthMs, label)
            },
            onClose = { adding = false }
        )
    }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButtonPosition = FabPosition.Center,
        floatingActionButton = {
            FloatingActionButton(onClick = { adding = true }, shape = CircleShape) {
                Icon(painter = painterResource(R.drawable.ic_add), contentDescription = "Add timer")
            }
        }
    ) { innerPadding ->
        if (timers.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("No timers yet", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(top = 16.dp, bottom = 88.dp)
            ) {
                items(timers, key = { it.id }) { timer ->
                    TimerRow(timer, now, onStart, onPause, onReset, onDelete)
                }
            }
        }
    }
}

@Composable
private fun TimerRow(
    timer: Timer,
    now: () -> Moment,
    onStart: (Timer) -> Unit,
    onPause: (Timer) -> Unit,
    onReset: (Timer) -> Unit,
    onDelete: (Timer) -> Unit
) {
    val remainingMs = remainingMsOf(timer, now)
    val done = remainingMs == 0L
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(text = timerTextOf(remainingMs), style = MaterialTheme.typography.displaySmall)
            Text(
                text = if (done) "Time's up, ${timer.name}" else timer.name,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (!done) {
            FilledTonalButton(onClick = { if (timer.isRunning) onPause(timer) else onStart(timer) }) {
                Text(if (timer.isRunning) "Pause" else "Start")
            }
        }
        IconButton(onClick = { onReset(timer) }, enabled = timer.count != PausableCount()) {
            Icon(painter = painterResource(R.drawable.ic_reset), contentDescription = "Reset ${timer.name}")
        }
        IconButton(onClick = { onDelete(timer) }) {
            Icon(painter = painterResource(R.drawable.ic_delete), contentDescription = "Delete ${timer.name}")
        }
    }
}

@Composable
private fun remainingMsOf(timer: Timer, now: () -> Moment): Long {
    var remainingMs by remember(timer) { mutableStateOf(timer.remaining(now())) }
    LaunchedEffect(timer) {
        while (timer.isRunning && remainingMs > 0) {
            delay((remainingMs - 1) % 1000 + 1)
            remainingMs = timer.remaining(now())
        }
    }
    return remainingMs
}

@Preview
@Composable
private fun TimerScreenPreview() {
    GetchoasapTheme {
        TimerScreen(
            timers = listOf(
                Timer(id = 1, lengthMs = 300_000, label = "Tea", count = PausableCount(60_000)),
                Timer(id = 2, lengthMs = 5_400_000),
                Timer(id = 3, lengthMs = 60_000, count = PausableCount(60_000))
            ),
            now = { Moment(0, 0, 0) },
            onAdd = { _, _ -> },
            onStart = {},
            onPause = {},
            onReset = {},
            onDelete = {}
        )
    }
}
