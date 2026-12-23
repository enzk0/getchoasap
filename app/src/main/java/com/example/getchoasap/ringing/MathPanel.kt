package com.example.getchoasap.ringing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.getchoasap.challenge.MathChallenge
import com.example.getchoasap.challenge.MathProgress

private const val DELETE = "Del"
private const val OK = "OK"
private const val MAX_DIGITS = 3
private val keys = listOf(
    listOf("1", "2", "3"),
    listOf("4", "5", "6"),
    listOf("7", "8", "9"),
    listOf(DELETE, "0", OK)
)

@Composable
fun MathPanel(progress: MathProgress, onAnswer: (Int) -> Unit, modifier: Modifier = Modifier) {
    var typed by rememberSaveable { mutableStateOf("") }
    var wrong by rememberSaveable { mutableStateOf(false) }

    fun press(key: String) {
        when (key) {
            DELETE -> typed = typed.dropLast(1)
            OK -> typed.toIntOrNull()?.let { number ->
                wrong = number != progress.question.answer
                typed = ""
                onAnswer(number)
            }
            else -> if (typed.length < MAX_DIGITS) typed += key
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LinearProgressIndicator(
            progress = { progress.correct / MathChallenge.NEEDED.toFloat() },
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            if (wrong) "Not right. Try this one." else "${progress.correct} of ${MathChallenge.NEEDED} correct",
            style = MaterialTheme.typography.bodyMedium
        )
        Text("${progress.question.text} = ${typed.ifEmpty { "?" }}", style = MaterialTheme.typography.headlineLarge)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            for (row in keys) {
                Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (key in row) {
                        FilledTonalButton(
                            onClick = { press(key) },
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        ) {
                            Text(key, style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
            }
        }
    }
}
