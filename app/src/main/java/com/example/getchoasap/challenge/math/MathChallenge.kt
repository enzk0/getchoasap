package com.example.getchoasap.challenge.math

import kotlin.random.Random

data class Question(val text: String, val answer: Int)

data class MathChallenge(val question: Question, val correct: Int = 0, val lastWasWrong: Boolean = false) {
    val progress: Float get() = (correct / NEEDED.toFloat()).coerceAtMost(1f)

    fun answer(number: Int, random: Random = Random.Default): MathChallenge {
        val right = number == question.answer
        return MathChallenge(
            question = generateSequence { nextQuestion(random) }.first { it != question },
            correct = if (right) correct + 1 else correct,
            lastWasWrong = !right
        )
    }

    companion object {
        const val NEEDED = 3
    }
}

fun nextQuestion(random: Random = Random.Default): Question {
    val a = random.nextInt(1, 100)
    val b = random.nextInt(1, 100)
    val x = random.nextInt(2, 13)
    val y = random.nextInt(2, 13)
    return when (random.nextInt(4)) {
        0 -> Question("$a + $b", a + b)
        1 -> Question("${maxOf(a, b)} − ${minOf(a, b)}", maxOf(a, b) - minOf(a, b))
        2 -> Question("$x × $y", x * y)
        else -> Question("${x * y} ÷ $y", x)
    }
}
