package com.example.getchoasap.data.alarm

import kotlin.random.Random

enum class ChallengeType { MOTION, MATH }

enum class ChallengeChoice(val type: ChallengeType?) {
    MOTION(ChallengeType.MOTION),
    MATH(ChallengeType.MATH),
    RANDOM(null)
}

fun <T> List<T>.randomOther(current: T, random: Random): T =
    filter { it != current }.random(random)
