package ru.eric.calorie.domain

/** One logged portion. Values are already recalculated for [grams]. */
data class Entry(
    val date: String,
    val meal: Meal,
    val name: String,
    val grams: Int,
    val kcal: Int,
    val protein: Double,
    val fat: Double,
    val carbs: Double,
    val timestamp: Long
)
