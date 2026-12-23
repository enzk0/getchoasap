package com.example.getchoasap.challenge.math

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MathChallengeTest {
    private val challenge = MathChallenge(Random(1))
    private val rightAnswer get() = challenge.progress.value.question.answer

    @Test
    fun threeRightAnswersFinishIt() {
        assertEquals(1 / 3f, challenge.answer(rightAnswer).progress, 0.001f)
        assertEquals(2 / 3f, challenge.answer(rightAnswer).progress, 0.001f)
        assertEquals(1f, challenge.answer(rightAnswer).progress, 0f)
    }

    @Test
    fun aRightAnswerBringsANewQuestion() {
        val first = challenge.progress.value.question
        challenge.answer(rightAnswer)
        assertNotEquals(first, challenge.progress.value.question)
        assertEquals(1, challenge.progress.value.correct)
    }

    @Test
    fun aWrongAnswerKeepsTheCountAndBringsANewQuestion() {
        challenge.answer(rightAnswer)
        val second = challenge.progress.value.question
        assertEquals(1 / 3f, challenge.answer(rightAnswer + 1).progress, 0.001f)
        assertNotEquals(second, challenge.progress.value.question)
        assertTrue(challenge.progress.value.lastWasWrong)
        assertEquals(1, challenge.progress.value.correct)
    }

    @Test
    fun everyQuestionFollowsTheRules() {
        val random = Random(7)
        val signs = mutableSetOf<String>()
        repeat(5_000) {
            val question = nextQuestion(random)
            val (left, sign, right) = question.text.split(" ")
            val a = left.toInt()
            val b = right.toInt()
            signs.add(sign)
            when (sign) {
                "+" -> {
                    assertEquals(a + b, question.answer)
                    assertTrue(question.text, a in 1..99 && b in 1..99)
                }
                "−" -> {
                    assertEquals(a - b, question.answer)
                    assertTrue(question.text, a in 1..99 && b in 1..99 && question.answer >= 0)
                }
                "×" -> {
                    assertEquals(a * b, question.answer)
                    assertTrue(question.text, a in 2..12 && b in 2..12)
                }
                "÷" -> {
                    assertEquals(a, question.answer * b)
                    assertTrue(question.text, b in 2..12 && question.answer in 2..12)
                }
            }
        }
        assertEquals(setOf("+", "−", "×", "÷"), signs)
    }
}
