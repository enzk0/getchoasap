package com.example.getchoasap.alarms

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.getchoasap.challenge.title
import com.example.getchoasap.data.alarm.ChallengeChoice

@Composable
fun ChallengePicker(selected: ChallengeChoice, onChange: (ChallengeChoice) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (choice in ChallengeChoice.entries) {
            FilterChip(
                selected = choice == selected,
                onClick = { onChange(choice) },
                label = { Text(choice.type?.title ?: "Random") }
            )
        }
    }
}
