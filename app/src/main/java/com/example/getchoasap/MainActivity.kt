package com.example.getchoasap

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.getchoasap.ui.theme.GetchoasapTheme
import kotlinx.coroutines.delay
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GetchoasapTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(modifier = Modifier.padding(innerPadding)) {
                        ShowTime()
                        AlarmScreen()
                    }
                }
            }
        }
    }
}

@Composable
fun ShowTime(modifier: Modifier = Modifier) {
    val customFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")
    var currentTime by remember { mutableStateOf(LocalTime.now().format(customFormatter)) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = LocalTime.now().format(customFormatter)
            delay(1000L)
        }
    }
    Text(
        text = "Formatted Time: $currentTime",
        modifier = modifier
    )
}

@Composable
fun AlarmRow(alarm: Alarm, onToggle: (Alarm, Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = alarm.describe(),
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = alarm.enabled,
            onCheckedChange = { newValue -> onToggle(alarm, newValue) }
        )
    }
}

@Composable
fun AlarmList(
    alarms: List<Alarm>,
    modifier: Modifier = Modifier,
    onToggle: (Alarm, Boolean) -> Unit
) {
    LazyColumn(modifier = modifier) {
        items(alarms, key = { it.id }) { alarm ->
            AlarmRow(alarm, onToggle)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DayPicker(selected: Set<DayOfWeek>, onChange: (Set<DayOfWeek>) -> Unit) {
    FlowRow {
        for (day in DayOfWeek.values()) {
            FilterChip(
                selected = day in selected,
                onClick = {
                    onChange(if (day in selected) selected - day else selected + day)
                },
                label = { Text(day.name.take(3)) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmScreen(modifier: Modifier = Modifier, viewModel: AlarmViewModel = viewModel()) {
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> Log.d("Perm", "notifications: $granted") }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    var showDialog by remember { mutableStateOf(false) }
    Button(onClick = { showDialog = true }) {
        Text("Add alarm")
    }
    val alarms by viewModel.alarms.collectAsState()
    if (showDialog) {
        val timePickerState = rememberTimePickerState()
        var selectedDays by remember { mutableStateOf(setOf<DayOfWeek>()) }
        AlertDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                Button(onClick = {
                    viewModel.addAlarm(
                        timePickerState.hour,
                        timePickerState.minute,
                        selectedDays
                    )
                    showDialog = false
                }) {
                    Text("OK")
                }
            },
            text = {
                Column {
                    TimePicker(state = timePickerState)
                    DayPicker(selected = selectedDays, onChange = { selectedDays = it })
                }
            }
        )
    }
    AlarmList(
        alarms = alarms,
        modifier = modifier,
        onToggle = viewModel::onToggle
    )
}

@Preview(showBackground = true)
@Composable
fun AlarmListPreview() {
    GetchoasapTheme {
        AlarmScreen()
    }
}