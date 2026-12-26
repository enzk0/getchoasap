package com.example.getchoasap.timer

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.example.getchoasap.data.Timer
import com.example.getchoasap.getchoasapApp
import com.example.getchoasap.ringing.AlarmActivity
import com.example.getchoasap.theme.GetchoasapTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class TimerActivity : ComponentActivity() {
    private val timers by lazy { getchoasapApp.timers }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        lifecycleScope.launch {
            timers.sounding.first { it.isEmpty() }
            if (getchoasapApp.wakeUp.ring.value != null) startActivity(AlarmActivity.intent(this@TimerActivity))
            finish()
        }
        setContent {
            BackHandler {}
            GetchoasapTheme {
                val ringing by timers.ringing.collectAsState()
                TimesUpScreen(ringing, onStop = { lifecycleScope.launch { timers.stopRinging() } })
            }
        }
    }

    companion object {
        fun intent(context: Context): Intent =
            Intent(context, TimerActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
    }
}

@Composable
private fun TimesUpScreen(ringing: List<Timer>, onStop: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.safeDrawingPadding().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Time's up", style = MaterialTheme.typography.displayMedium)
                for (timer in ringing) {
                    Text(timer.name, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                }
            }
            Button(onClick = onStop, modifier = Modifier.fillMaxWidth().height(64.dp)) {
                Text("Stop", style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}

@Preview
@Composable
private fun TimesUpScreenPreview() {
    GetchoasapTheme {
        TimesUpScreen(listOf(Timer(lengthMs = 300_000, label = "Tea"), Timer(lengthMs = 60_000)), onStop = {})
    }
}
