package com.example.getchoasap.challenge.math

import com.example.getchoasap.challenge.ChallengeState
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class Question(val text: String, val answer: Int)

data class MathProgress(val question: Question, val correct: Int = 0, val lastWasWrong: Boolean = false)

class MathChallenge(private val random: Random = Random.Default) {
    private val _progress = MutableStateFlow(MathProgress(nextQuestion(random)))
    val progress: StateFlow<MathProgress> = _progress.asStateFlow()

    fun answer(number: Int): ChallengeState.Measuring {
        _progress.update { current ->
            val right = number == current.question.answer
            MathProgress(
                question = differentQuestion(current.question),
                correct = if (right) current.correct + 1 else current.correct,
                lastWasWrong = !right
            )
        }
        return ChallengeState.Measuring((_progress.value.correct / NEEDED.toFloat()).coerceAtMost(1f))
    }

    private fun differentQuestion(old: Question): Question =
        generateSequence { nextQuestion(random) }.first { it != old }

    companion object {
        const val NEEDED = 3
    }
}

fun nextQuestion(random: Random): Question {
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