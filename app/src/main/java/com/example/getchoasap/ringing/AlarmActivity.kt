package com.example.getchoasap.ringing

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.SystemClock
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.example.getchoasap.challenge.math.MathPanel
import com.example.getchoasap.challenge.motion.MotionPanel
import com.example.getchoasap.data.ChallengeType
import com.example.getchoasap.getchoasapApp
import com.example.getchoasap.theme.GetchoasapTheme
import com.example.getchoasap.wakeup.Ring
import com.example.getchoasap.wakeup.WakeUp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AlarmActivity : ComponentActivity() {
    private val wakeUp by lazy { getchoasapApp.wakeUp }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        lifecycleScope.launch {
            val fromHistory = intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0
            if (savedInstanceState == null && intent.action == ACTION_RING_NOW && !fromHistory) {
                ringWith(this@AlarmActivity, quietly = true) { ringNow() }
            }
            wakeUp.ring.first { ring -> ring == null }
            finish()
        }
        setContent {
            BackHandler {}
            GetchoasapTheme {
                val ring by wakeUp.ring.collectAsState()
                ring?.let { current -> key(current) { Challenge(current) } }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        wakeUp.ring.value?.screenShown(SystemClock.elapsedRealtime())
    }

    override fun onStop() {
        wakeUp.ring.value?.screenHidden(SystemClock.elapsedRealtime())
        super.onStop()
    }

    @Composable
    private fun Challenge(ring: Ring) {
        val started by ring.challengeStarted.collectAsState()
        val type by ring.challenge.collectAsState()
        ChallengeScreen(
            started = started,
            secondsUntilStop = secondsUntilStop(ring),
            snoozesLeft = ring.snoozesLeft,
            onStartChallenge = { change { startChallenge(ring) } },
            onSnooze = { change { snooze(ring) } },
            onSwitchChallenge = ring::switchChallenge,
            onStop = { change { stop(ring) } },
            challenge = { modifier ->
                when (type) {
                    ChallengeType.MOTION -> MotionPanel(
                        onState = { state -> change { report(ring, ChallengeType.MOTION, state) } },
                        modifier = modifier
                    )
                    ChallengeType.MATH -> {
                        val math = ring.math
                        val progress by math.progress.collectAsState()
                        MathPanel(
                            progress = progress,
                            onAnswer = { number ->
                                val state = math.answer(number)
                                change { report(ring, ChallengeType.MATH, state) }
                            },
                            modifier = modifier
                        )
                    }
                }
            }
        )
    }

    private fun change(work: suspend WakeUp.() -> Unit) {
        lifecycleScope.launch { wakeUp.work() }
    }

    companion object {
        private const val ACTION_RING_NOW = "RING_NOW"

        fun intent(context: Context): Intent =
            Intent(context, AlarmActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)

        fun ringNowIntent(context: Context): Intent = intent(context).setAction(ACTION_RING_NOW)
    }
}

@Composable
private fun secondsUntilStop(ring: Ring): Int {
    fun secondsNow() = ((ring.untilStop(SystemClock.elapsedRealtime()) + 999) / 1000).toInt()
    var seconds by remember { mutableIntStateOf(secondsNow()) }
    LaunchedEffect(Unit) {
        while (seconds > 0) {
            delay(200)
            seconds = secondsNow()
        }
    }
    return seconds
}
