package com.example.getchoasap.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.getchoasap.alarms.AlarmListScreen
import com.example.getchoasap.alarms.AlarmViewModel
import com.example.getchoasap.getchoasapApp
import com.example.getchoasap.ringing.AlarmActivity
import com.example.getchoasap.stopwatch.StopwatchScreen
import com.example.getchoasap.stopwatch.StopwatchViewModel
import com.example.getchoasap.system.useDarkSystemBars
import com.example.getchoasap.theme.GetchoasapTheme
import com.example.getchoasap.timer.TimesUpActivity
import com.example.getchoasap.timer.TimerScreen
import com.example.getchoasap.timer.TimerService
import com.example.getchoasap.timer.TimerViewModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        useDarkSystemBars()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { getchoasapApp.timerRepository.ringWhileOpen { TimerService.start(this@MainActivity) } }
                combine(getchoasapApp.wakeUp.ring, getchoasapApp.timerRepository.sounding) { ring, sounding ->
                    when {
                        ring != null -> AlarmActivity.intent(this@MainActivity)
                        sounding.isNotEmpty() -> TimesUpActivity.intent(this@MainActivity)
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
    AlarmListScreen(
        alarms = alarms,
        streak = streak,
        draft = viewModel.draft,
        copyingRingtone = viewModel.copyingRingtone,
        onEdit = viewModel::edit,
        onCopyRingtone = viewModel::copyRingtone,
        onClose = viewModel::closeEditor,
        onSaveDraft = viewModel::saveDraft,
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
