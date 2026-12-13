package ru.eric.calorie.domain

/** Nutrition values per 100 grams. */
data class Product(
    val id: String,
    val name: String,
    val kcal: Double,
    val protein: Double,
    val fat: Double,
    val carbs: Double,
    val isCustom: Boolean = false
)
