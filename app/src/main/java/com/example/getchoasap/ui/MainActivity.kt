package com.example.getchoasap.ui

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.getchoasap.R
import com.example.getchoasap.data.Alarm
import com.example.getchoasap.data.Streak
import com.example.getchoasap.getchoasapApp
import com.example.getchoasap.ringing.AlarmActivity
import com.example.getchoasap.stopwatch.StopwatchScreen
import com.example.getchoasap.stopwatch.StopwatchViewModel
import com.example.getchoasap.theme.GetchoasapTheme
import com.example.getchoasap.timer.TimerActivity
import com.example.getchoasap.timer.TimerScreen
import com.example.getchoasap.timer.TimerService
import com.example.getchoasap.timer.TimerViewModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalTime

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { getchoasapApp.timers.ringWhileOpen { TimerService.start(this@MainActivity) } }
                combine(getchoasapApp.wakeUp.ring, getchoasapApp.timers.sounding) { ring, sounding ->
                    when {
                        ring != null -> AlarmActivity.intent(this@MainActivity)
                        sounding.isNotEmpty() -> TimerActivity.intent(this@MainActivity)
                        else -> null
                    }
                }.collect { screen -> if (screen != null) startActivity(screen) }
            }
        }
        setContent {
            GetchoasapTheme {
                AskForPermissions()
                val alarmViewModel: AlarmViewModel = viewModel(factory = AlarmViewModel.Factory)
                MainTabs { tab ->
                    when (tab) {
                        MainTab.ALARM -> AlarmTab(alarmViewModel)
                        MainTab.STOPWATCH -> StopwatchTab()
                        MainTab.TIMER -> TimerTab()
                    }
                }
            }
        }
    }
}

@Composable
private fun AlarmTab(viewModel: AlarmViewModel) {
    val alarms by viewModel.alarms.collectAsState()
    val streak by viewModel.streak.collectAsState()
    AlarmScreen(
        alarms = alarms,
        streak = streak,
        draft = viewModel.draft,
        onEdit = viewModel::edit,
        onClose = viewModel::closeEditor,
        onSave = viewModel::save,
        onDelete = viewModel::delete
    )
}

@Composable
private fun StopwatchTab() {
    val viewModel: StopwatchViewModel = viewModel(factory = StopwatchViewModel.Factory)
    val stopwatch by viewModel.stopwatch.collectAsState()
    stopwatch?.let { current ->
        StopwatchScreen(
            stopwatch = current,
            now = LocalContext.current.getchoasapApp.phoneTime::now,
            onStart = viewModel::start,
            onPause = viewModel::pause,
            onLap = viewModel::lap,
            onReset = viewModel::reset
        )
    }
}

@Composable
private fun TimerTab() {
    val viewModel: TimerViewModel = viewModel(factory = TimerViewModel.Factory)
    val timers by viewModel.all.collectAsState()
    timers?.let { current ->
        TimerScreen(
            timers = current,
            now = LocalContext.current.getchoasapApp.phoneTime::now,
            onAdd = viewModel::add,
            onStart = viewModel::start,
            onPause = viewModel::pause,
            onReset = viewModel::reset,
            onDelete = viewModel::delete
        )
    }
}

@Composable
fun AlarmRow(alarm: Alarm, onSave: (Alarm) -> Unit, onClick: (Alarm) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(alarm) }
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = alarm.timeText,
                    style = MaterialTheme.typography.displaySmallEmphasized,
                    modifier = Modifier.alignByBaseline()
                )
                Text(
                    text = alarm.period,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.alignByBaseline()
                )
            }
            AlarmDetails(label = alarm.label, repeatText = alarm.repeatText)
        }
        Switch(
            checked = alarm.enabled,
            onCheckedChange = { isOn -> onSave(alarm.copy(enabled = isOn)) }
        )
    }
}

@Composable
private fun AlarmDetails(label: String?, repeatText: String) {
    val style = MaterialTheme.typography.bodyMedium
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        if (label != null) {
            Text(text = "$label,", style = style, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(text = repeatText, style = style, color = color)
    }
}

@Composable
fun AlarmList(
    alarms: List<Alarm>,
    streak: Streak,
    modifier: Modifier = Modifier,
    onSave: (Alarm) -> Unit,
    onClick: (Alarm) -> Unit
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 88.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            CurrentTimeClock(modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 16.dp))
        }
        streakTextOf(streak)?.let { text ->
            item {
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }
        items(alarms, key = { it.id }) { alarm ->
            AlarmRow(alarm, onSave, onClick)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmScreen(
    alarms: List<Alarm>,
    streak: Streak,
    draft: Alarm?,
    onEdit: (Alarm) -> Unit,
    onClose: () -> Unit,
    onSave: (Alarm) -> Unit,
    onDelete: (Alarm) -> Unit,
    modifier: Modifier = Modifier
) {
    if (draft != null) {
        AlarmDialog(
            draft = draft,
            onEdit = onEdit,
            onClose = onClose,
            onSave = onSave,
            onDelete = onDelete
        )
    }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.app_name), modifier = Modifier.padding(start = 8.dp)) })
        },
        floatingActionButtonPosition = FabPosition.Center,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    val now = LocalTime.now()
                    onEdit(Alarm(hour = now.hour, minute = now.minute))
                },
                shape = CircleShape
            ) {
                Icon(painter = painterResource(R.drawable.ic_add), contentDescription = "Add alarm")
            }
        }
    ) { innerPadding ->
        AlarmList(
            alarms = alarms,
            streak = streak,
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            onSave = onSave,
            onClick = onEdit
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AlarmScreenPreview() {
    GetchoasapTheme {
        AlarmScreen(
            alarms = listOf(
                Alarm(id = 1, hour = 6, minute = 30, label = "Gym", days = setOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY)),
                Alarm(id = 2, hour = 13, minute = 5, enabled = false)
            ),
            streak = Streak(days = 4, charges = 1),
            draft = null,
            onEdit = {},
            onClose = {},
            onSave = {},
            onDelete = {}
        )
    }
}
