package com.example.getchoasap.data

import org.junit.Assert.assertEquals
import org.junit.Test

class AlarmTest {
    @Test
    fun timeIsShownWithAmAndPm() {
        assertEquals("12:00 am", Alarm(hour = 0).formatTime())
        assertEquals("07:05 am", Alarm(hour = 7, minute = 5).formatTime())
        assertEquals("12:00 pm", Alarm(hour = 12).formatTime())
        assertEquals("11:45 pm", Alarm(hour = 23, minute = 45).formatTime())
    }
}
