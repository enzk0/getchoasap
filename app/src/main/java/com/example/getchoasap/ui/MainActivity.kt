package com.example.getchoasap.ui

import android.Manifest
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.getchoasap.ringing.AlarmActivity
import com.example.getchoasap.ringing.AlarmService
import com.example.getchoasap.ui.theme.GetchoasapTheme
import kotlinx.coroutines.launch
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
                AlarmService.ringing.collect { ringing ->
                    if (ringing) startActivity(AlarmActivity.intent(this@MainActivity))
                }
            }
        }
        setContent {
            GetchoasapTheme {
                AlarmScreen()
            }
        }
    }
}

@Composable
fun AlarmRow(alarm: Alarm, onToggle: (Alarm, Boolean) -> Unit, onClick: (Alarm) -> Unit) {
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
            onCheckedChange = { newValue -> onToggle(alarm, newValue) }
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
    modifier: Modifier = Modifier,
    onToggle: (Alarm, Boolean) -> Unit,
    onClick: (Alarm) -> Unit
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 88.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            CurrentTimeClock(modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 32.dp))
        }
        items(alarms, key = { it.id }) { alarm ->
            AlarmRow(alarm, onToggle, onClick)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmScreen(modifier: Modifier = Modifier, viewModel: AlarmViewModel = viewModel()) {
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results -> Log.d("Perm", "results: $results") }

    LaunchedEffect(Unit) {
        val permissions = mutableListOf(Manifest.permission.CAMERA)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        launcher.launch(permissions.toTypedArray())
    }

    var draft by remember { mutableStateOf<Alarm?>(null) }
    val alarms by viewModel.alarms.collectAsState()
    draft?.let { alarm ->
        AlarmDialog(
            alarm = alarm,
            onDismiss = { draft = null },
            onSave = { edited ->
                viewModel.save(edited)
                draft = null
            },
            onDelete = {
                viewModel.delete(alarm)
                draft = null
            }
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
                    draft = Alarm(hour = now.hour, minute = now.minute)
                },
                shape = CircleShape
            ) {
                Icon(painter = painterResource(R.drawable.ic_add), contentDescription = "Add alarm")
            }
        }
    ) { innerPadding ->
        AlarmList(
            alarms = alarms,
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            onToggle = viewModel::onToggle,
            onClick = { draft = it }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AlarmListPreview() {
    GetchoasapTheme {
        AlarmScreen()
    }
}
