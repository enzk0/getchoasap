package com.example.getchoasap.challenge.math

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MathChallengeTest {
    private val random = Random(1)
    private val start = MathChallenge(nextQuestion(random))

    private fun MathChallenge.answerRight() = answer(question.answer, random)

    @Test
    fun threeRightAnswersFinishIt() {
        val first = start.answerRight()
        val second = first.answerRight()
        assertEquals(1 / 3f, first.progress, 0.001f)
        assertEquals(2 / 3f, second.progress, 0.001f)
        assertEquals(1f, second.answerRight().progress, 0f)
    }

    @Test
    fun aRightAnswerBringsANewQuestion() {
        val next = start.answerRight()
        assertNotEquals(start.question, next.question)
        assertEquals(1, next.correct)
    }

    @Test
    fun aWrongAnswerKeepsTheCountAndBringsANewQuestion() {
        val first = start.answerRight()
        val next = first.answer(first.question.answer + 1, random)
        assertNotEquals(first.question, next.question)
        assertTrue(next.lastWasWrong)
        assertEquals(1, next.correct)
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
