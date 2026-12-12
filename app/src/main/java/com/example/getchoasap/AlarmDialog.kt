package com.example.getchoasap

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TimeScroll
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import java.time.DayOfWeek
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmDialog(
    alarm: Alarm?,
    onDismiss: () -> Unit,
    onSave: (hour: Int, minute: Int, label: String?, days: Set<DayOfWeek>) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val timePickerState = rememberTimePickerState(
        initialHour = alarm?.hour ?: LocalTime.now().hour,
        initialMinute = alarm?.minute ?: LocalTime.now().minute,
        is24Hour = false
    )
    LaunchedEffect(timePickerState) {
        var previousHour = timePickerState.hour
        snapshotFlow { timePickerState.hour }.collect { currentHour ->
            val newHour = flipPeriodAtTwelve(previousHour, currentHour)
            previousHour = newHour
            timePickerState.hour = newHour
            timePickerState.hourInput = newHour
        }
    }
    var label by remember { mutableStateOf(alarm?.label ?: "") }
    var days by remember { mutableStateOf(alarm?.days ?: emptySet()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onDelete != null) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            painter = painterResource(R.drawable.ic_delete),
                            contentDescription = "Delete alarm"
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
                Button(onClick = {
                    onSave(
                        timePickerState.hour,
                        timePickerState.minute,
                        label.trim().ifEmpty { null },
                        days
                    )
                }) {
                    Text("OK")
                }
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                TimeScroll(state = timePickerState, shapes = TimePickerDefaults.shapes())
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Label") },
                    singleLine = true
                )
                DayPicker(selected = days, onChange = { days = it })
            }
        }
    )
}
