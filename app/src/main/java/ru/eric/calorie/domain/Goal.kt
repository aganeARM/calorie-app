package ru.eric.calorie.domain

/** Fitness goal chosen on onboarding. */
enum class Goal(val key: String) {
    LOSE("lose"),
    KEEP("keep"),
    GAIN("gain");

    companion object {
        fun fromKey(key: String?): Goal = entries.firstOrNull { it.key == key } ?: LOSE
    }
}
