package com.example.getchoasap.alarms

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.getchoasap.theme.GetchoasapTheme
import kotlinx.coroutines.delay
import java.time.LocalDateTime

private val digitsCentered = LineHeightStyle(
    alignment = LineHeightStyle.Alignment(topRatio = 0.56f),
    trim = LineHeightStyle.Trim.None
)

@Composable
fun CurrentTimeClock(modifier: Modifier = Modifier) {
    var clockText by remember { mutableStateOf(clockTextOf(LocalDateTime.now())) }

    LaunchedEffect(Unit) {
        while (true) {
            clockText = clockTextOf(LocalDateTime.now())
            delay(1000L)
        }
    }
    SplitClock(clockText, modifier)
}

@Composable
fun SplitClock(text: ClockText, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .widthIn(max = 420.dp)
            .fillMaxWidth()
            .clearAndSetSemantics {
                contentDescription = "${text.hour}:${text.minute} ${text.period}, ${text.date}"
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BoxWithConstraints(modifier = Modifier.weight(1f)) {
                val digitSize = maxWidth * 0.33f
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SplitDigits(text.hour, digitSize, Modifier.weight(1f))
                    ClockColon(digitSize)
                    SplitDigits(text.minute, digitSize, Modifier.weight(1f))
                }
            }
            PeriodColumn(period = text.period, modifier = Modifier.padding(start = 12.dp))
        }
        Text(
            text = text.date,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.offset(y = (-16).dp)
        )
    }
}

@Composable
private fun PeriodColumn(period: String, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.onBackground
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        for (option in listOf("AM", "PM")) {
            Text(
                text = option,
                style = MaterialTheme.typography.headlineSmall,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = if (option == period) color else color.copy(alpha = 0.3f)
            )
        }
    }
}

@Composable
private fun SplitDigits(digits: String, digitSize: Dp, modifier: Modifier = Modifier) {
    val gapColor = MaterialTheme.colorScheme.background
    val fontSize = with(LocalDensity.current) { digitSize.toSp() }
    Text(
        text = digits,
        fontSize = fontSize,
        lineHeight = fontSize,
        style = LocalTextStyle.current.copy(lineHeightStyle = digitsCentered),
        textAlign = TextAlign.Center,
        fontWeight = FontWeight.Black,
        softWrap = false,
        modifier = modifier.drawWithContent {
            drawContent()
            val middle = size.height / 2
            drawLine(
                color = gapColor,
                start = Offset(0f, middle),
                end = Offset(size.width, middle),
                strokeWidth = 4.dp.toPx()
            )
        }
    )
}

@Composable
private fun ClockColon(digitSize: Dp) {
    val dotSize = digitSize * 0.09f
    Column(verticalArrangement = Arrangement.spacedBy(dotSize * 1.6f)) {
        repeat(2) {
            Spacer(
                modifier = Modifier
                    .size(dotSize)
                    .background(MaterialTheme.colorScheme.onBackground)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SplitClockPreview() {
    GetchoasapTheme {
        SplitClock(ClockText("08", "20", "AM", "Tue, Dec 22"), Modifier.width(360.dp))
    }
}
