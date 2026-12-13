package ru.eric.calorie.domain

/**
 * Pure nutrition math: no Android dependencies, covered by unit tests.
 *
 * Daily norm uses Mifflin-St Jeor with a sedentary activity factor (1.2)
 * and a goal coefficient.
 */
object Nutrition {

    const val DEFAULT_NORM = 2000
    const val ACTIVITY_FACTOR = 1.2

    /** Basal metabolic rate, kcal. */
    fun bmr(sex: Sex, weightKg: Int, heightCm: Int, age: Int): Double {
        val base = 10.0 * weightKg + 6.25 * heightCm - 5.0 * age
        return base + if (sex == Sex.MALE) 5.0 else -161.0
    }

    /** Goal coefficient applied to the daily energy need. */
    fun goalFactor(goal: Goal): Double = when (goal) {
        Goal.LOSE -> 0.8
        Goal.KEEP -> 1.0
        Goal.GAIN -> 1.1
    }

    /** Daily calories: BMR × activity × goal coefficient. */
    fun dailyNorm(sex: Sex, weightKg: Int, heightCm: Int, age: Int, goal: Goal): Int =
        Math.round(bmr(sex, weightKg, heightCm, age) * ACTIVITY_FACTOR * goalFactor(goal)).toInt()

    fun waterNorm(weightKg: Int): Double = Math.round(weightKg * 0.03 * 10) / 10.0

    fun scalePer100(per100: Double, grams: Int): Double = per100 * grams / 100.0

    fun kcal(per100: Double, grams: Int): Int = Math.round(per100 * grams / 100.0).toInt()

    fun isOverLimit(total: Int, norm: Int): Boolean = total > norm

    fun remaining(total: Int, norm: Int): Int = (norm - total).coerceAtLeast(0)

    fun excess(total: Int, norm: Int): Int = (total - norm).coerceAtLeast(0)

    fun progressPercent(total: Int, norm: Int): Int {
        if (norm <= 0) return 0
        return ((total.toLong() * 100) / norm).coerceIn(0, 100).toInt()
    }

    fun isValidWeight(value: Int?): Boolean = value != null && value in 30..250

    fun isValidAge(value: Int?): Boolean = value != null && value in 10..100

    fun isValidHeight(value: Int?): Boolean = value != null && value in 100..250

    fun isValidGrams(value: Int?): Boolean = value != null && value in 1..3000

    fun isValidName(value: String?): Boolean = !value.isNullOrBlank()

    fun macrosText(protein: Double, fat: Double, carbs: Double): String =
        "Б: ${round1(protein)} г · Ж: ${round1(fat)} г · У: ${round1(carbs)} г"

    fun round1(value: Double): String {
        val rounded = Math.round(value * 10) / 10.0
        return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
    }
}
