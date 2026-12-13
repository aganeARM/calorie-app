package ru.eric.calorie.domain

/** Meal of the day. Snacks are stored separately: they are added with one tap. */
enum class Meal(val key: String) {
    BREAKFAST("breakfast"),
    LUNCH("lunch"),
    DINNER("dinner"),
    SNACK("snack");

    companion object {
        fun fromKey(key: String?): Meal = entries.firstOrNull { it.key == key } ?: SNACK
    }
}
