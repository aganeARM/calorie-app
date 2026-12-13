package ru.eric.calorie.data

import ru.eric.calorie.domain.Meal

/** Ready-made snacks for the one-tap buttons on the dashboard. */
data class SnackItem(
    val key: String,
    val name: String,
    val kcal: Int,
    val protein: Double,
    val fat: Double,
    val carbs: Double,
    val meal: Meal = Meal.SNACK
)

object Snacks {
    val all: List<SnackItem> = listOf(
        SnackItem("apple", "Яблоко", 52, 0.4, 0.2, 14.0),
        SnackItem("banana", "Банан", 89, 1.5, 0.2, 21.0),
        SnackItem("chocolate", "Шоколад", 235, 3.3, 13.2, 26.0),
        SnackItem("chips", "Чипсы", 274, 3.0, 17.4, 26.6)
    )
}
