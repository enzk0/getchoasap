package com.example.getchoasap.timer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private const val DELETE = "Del"
private const val MAX_DIGITS = 6
private val keys = listOf(
    listOf("1", "2", "3"),
    listOf("4", "5", "6"),
    listOf("7", "8", "9"),
    listOf("00", "0", DELETE)
)

@Composable
fun NewTimerDialog(onStart: (lengthMs: Long, label: String?) -> Unit, onClose: () -> Unit) {
    var digits by rememberSaveable { mutableStateOf("") }
    var label by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = {
            TextButton(
                onClick = { onStart(lengthOf(digits), label.trim().ifEmpty { null }) },
                enabled = lengthOf(digits) > 0
            ) { Text("Start") }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("Cancel") } },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(typedLengthOf(digits), style = MaterialTheme.typography.headlineMedium)
                NumberPad(onPress = { key -> digits = digitsAfter(digits, key) })
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Label") },
                    singleLine = true
                )
            }
        }
    )
}

@Composable
private fun NumberPad(onPress: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (row in keys) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                for (key in row) {
                    FilledTonalButton(
                        onClick = { onPress(key) },
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.weight(1f).height(52.dp)
                    ) {
                        Text(key, style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }
    }
}

private fun digitsAfter(digits: String, key: String): String =
    if (key == DELETE) digits.dropLast(1) else (digits + key).trimStart('0').take(MAX_DIGITS)

private fun typedLengthOf(digits: String): String {
    val (hours, minutes, seconds) = digits.padStart(MAX_DIGITS, '0').chunked(2)
    return "${hours}h ${minutes}m ${seconds}s"
}
