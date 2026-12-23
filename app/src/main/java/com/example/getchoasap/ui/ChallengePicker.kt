package com.example.getchoasap.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.getchoasap.data.ChallengeChoice

@Composable
fun ChallengePicker(selected: ChallengeChoice, onChange: (ChallengeChoice) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (choice in ChallengeChoice.entries) {
            FilterChip(
                selected = choice == selected,
                onClick = { onChange(choice) },
                label = { Text(nameOf(choice)) }
            )
        }
    }
}

private fun nameOf(choice: ChallengeChoice): String = when (choice) {
    ChallengeChoice.MOTION -> "Move"
    ChallengeChoice.MATH -> "Math"
    ChallengeChoice.RANDOM -> "Random"
}
