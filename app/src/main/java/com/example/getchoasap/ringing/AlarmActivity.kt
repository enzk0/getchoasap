package com.example.getchoasap.ringing

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.example.getchoasap.getchoasapApp
import com.example.getchoasap.motion.MotionCheck
import com.example.getchoasap.motion.MotionState
import com.example.getchoasap.motion.UnavailableReason
import com.example.getchoasap.theme.GetchoasapTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AlarmActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        val wakeUp = getchoasapApp.wakeUp
        lifecycleScope.launch {
            wakeUp.alarm.first { alarm -> alarm == null }
            finish()
        }
        setContent {
            BackHandler {}
            GetchoasapTheme {
                var motion by remember { mutableStateOf<MotionState>(MotionState.Measuring(0f)) }
                Surface(modifier = Modifier.fillMaxSize()) {
                    Column(modifier = Modifier.fillMaxSize().padding(32.dp)) {
                        Text(
                            "Getcho ASAP!"
                        )
                        when (val state = motion) {
                            is MotionState.Measuring -> LinearProgressIndicator(
                                progress = { state.progress },
                                modifier = Modifier.fillMaxWidth()
                            )
                            is MotionState.Unavailable -> Text(messageFor(state.reason))
                        }
                        MotionCheck(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            onState = { state ->
                                motion = state
                                if (state is MotionState.Measuring) wakeUp.progress(state.progress)
                            }
                        )
                        Button(onClick = { wakeUp.stop() }) { Text("Stop") }
                    }
                }
            }
        }
    }

    private fun messageFor(reason: UnavailableReason): String {
        val problem = when (reason) {
            UnavailableReason.NO_PERMISSION -> "Camera permission is off."
            UnavailableReason.NO_FRONT_CAMERA -> "No front camera found."
            UnavailableReason.CAMERA_FAILED -> "The camera can't start."
            UnavailableReason.DETECTION_FAILING -> "Movement detection isn't working."
        }
        return "$problem Use the Stop button."
    }

    companion object {
        fun intent(context: Context): Intent =
            Intent(context, AlarmActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
    }
}
