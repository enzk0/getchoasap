package com.example.getchoasap.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import com.example.getchoasap.R
import com.example.getchoasap.data.Alarm
import java.time.DayOfWeek

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmDialog(
    alarm: Alarm,
    onDismiss: () -> Unit,
    onSave: (Alarm) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val timePickerState = rememberTimePickerState(
        initialHour = alarm.hour,
        initialMinute = alarm.minute,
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
    var label by remember { mutableStateOf(alarm.label ?: "") }
    var days by remember { mutableStateOf(alarm.days) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onDelete != null && alarm.id != 0) {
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
                        alarm.copy(
                            hour = timePickerState.hour,
                            minute = timePickerState.minute,
                            label = label.trim().ifEmpty { null },
                            days = days,
                            enabled = true
                        )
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

fun flipPeriodAtTwelve(previousHour: Int, currentHour: Int): Int {
    val start = previousHour % 12
    val step = (currentHour % 12 - start + 18) % 12 - 6
    val crossedTwelve = start + step !in 0..11
    val samePeriod = previousHour / 12 == currentHour / 12
    return if (crossedTwelve && samePeriod) (currentHour + 12) % 24 else currentHour
}
