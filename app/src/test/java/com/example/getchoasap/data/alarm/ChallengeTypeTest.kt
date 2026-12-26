package com.example.getchoasap.data.alarm

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Test

class ChallengeTypeTest {
    @Test
    fun anotherChallengeIsAnyOfTheOthersButNeverTheCurrentOne() {
        val random = Random(3)
        val picked = List(100) { listOf("move", "math", "moles").randomOther("math", random) }
        assertEquals(setOf("move", "moles"), picked.toSet())
    }

    @Test
    fun everyChallengeCanBeChosenForAnAlarm() {
        assertEquals(ChallengeType.entries.toSet(), ChallengeChoice.entries.mapNotNull { it.type }.toSet())
    }
}
