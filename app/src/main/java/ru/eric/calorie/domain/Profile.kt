package ru.eric.calorie.domain

/** User profile filled on onboarding. */
data class Profile(
    val name: String,
    val age: Int,
    val height: Int,
    val sex: Sex,
    val goal: Goal,
    val startWeight: Int,
    val targetWeight: Int,
    val dailyNorm: Int,
    val waterNorm: Double
)
