package com.example.getchoasap.alarms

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
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.example.getchoasap.R
import com.example.getchoasap.data.alarm.Alarm
import java.time.DayOfWeek

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmDialog(
    draft: Alarm,
    copyingRingtone: Boolean,
    onEdit: (Alarm) -> Unit,
    onCopyRingtone: (suspend () -> String?) -> Unit,
    onClose: () -> Unit,
    onSave: (hour: Int, minute: Int) -> Unit,
    onDelete: (Alarm) -> Unit
) {
    val timePickerState = rememberTimePickerState(
        initialHour = draft.hour,
        initialMinute = draft.minute,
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

    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (draft.id != 0) {
                    IconButton(onClick = { onDelete(draft) }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_delete),
                            contentDescription = "Delete alarm"
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                TextButton(onClick = onClose) {
                    Text("Cancel")
                }
                Button(
                    onClick = { onSave(timePickerState.hour, timePickerState.minute) },
                    enabled = !copyingRingtone
                ) {
                    Text("OK")
                }
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                TimeScroll(state = timePickerState, shapes = TimePickerDefaults.shapes())
                OutlinedTextField(
                    value = draft.label ?: "",
                    onValueChange = { onEdit(draft.copy(label = it)) },
                    label = { Text("Label") },
                    singleLine = true
                )
                DayPicker(selected = draft.days, onChange = { onEdit(draft.copy(days = it)) })
                ChallengePicker(selected = draft.challenge, onChange = { onEdit(draft.copy(challenge = it)) })
                RingtonePicker(
                    selected = draft.ringtone,
                    copying = copyingRingtone,
                    onChange = { onEdit(draft.copy(ringtone = it)) },
                    onCopy = onCopyRingtone
                )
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
