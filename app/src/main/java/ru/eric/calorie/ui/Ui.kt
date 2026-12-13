package ru.eric.calorie.ui

import android.content.Context
import ru.eric.calorie.R
import ru.eric.calorie.domain.Meal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Small UI helpers: titles, number formatting, shared strings. */
object Ui {

    fun mealTitleRes(meal: Meal): Int = when (meal) {
        Meal.BREAKFAST -> R.string.meal_breakfast
        Meal.LUNCH -> R.string.meal_lunch
        Meal.DINNER -> R.string.meal_dinner
        Meal.SNACK -> R.string.snacks_title
    }

    fun macrosText(context: Context, protein: Double, fat: Double, carbs: Double): String =
        context.getString(
            R.string.macros_format,
            round1(protein),
            round1(fat),
            round1(carbs)
        )

    fun round1(value: Double): String {
        val rounded = Math.round(value * 10) / 10.0
        return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
    }

    fun todayTitle(): String =
        SimpleDateFormat("d MMMM", Locale.forLanguageTag("ru")).format(Date())
}
