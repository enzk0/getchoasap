package com.example.getchoasap.alarms

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class ClockText(
    val hour: String,
    val minute: String,
    val period: String,
    val date: String
)

private val hourFormat = DateTimeFormatter.ofPattern("hh", Locale.US)
private val minuteFormat = DateTimeFormatter.ofPattern("mm", Locale.US)
private val periodFormat = DateTimeFormatter.ofPattern("a", Locale.US)
private val dateFormat = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US)

fun clockTextOf(now: LocalDateTime): ClockText = ClockText(
    hour = now.format(hourFormat),
    minute = now.format(minuteFormat),
    period = now.format(periodFormat),
    date = now.format(dateFormat)
)
