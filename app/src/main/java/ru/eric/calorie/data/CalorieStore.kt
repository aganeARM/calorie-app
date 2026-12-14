package ru.eric.calorie.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import ru.eric.calorie.domain.Entry
import ru.eric.calorie.domain.Goal
import ru.eric.calorie.domain.Meal
import ru.eric.calorie.domain.Product
import ru.eric.calorie.domain.Profile
import ru.eric.calorie.domain.Sex
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Local storage: profile, food log and custom products.
 * Everything is offline, in SharedPreferences, without third-party libraries.
 */
object CalorieStore {

    private const val PREFS = "calorie_app"
    private const val KEY_NAME = "name"
    private const val KEY_AGE = "age"
    private const val KEY_HEIGHT = "height"
    private const val KEY_SEX = "sex"
    private const val KEY_GOAL = "goal"
    private const val KEY_START = "start_weight"
    private const val KEY_TARGET = "target_weight"
    private const val KEY_NORM = "daily_norm"
    private const val KEY_WATER = "water_norm"
    private const val KEY_ENTRIES = "entries"
    private const val KEY_CUSTOM = "custom_products"

    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        if (!::prefs.isInitialized) {
            prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        }
    }

    // ---------- profile ----------

    fun hasProfile(): Boolean = prefs.contains(KEY_NORM)

    fun profile(): Profile? {
        if (!hasProfile()) return null
        return Profile(
            name = prefs.getString(KEY_NAME, "").orEmpty(),
            age = prefs.getInt(KEY_AGE, 20),
            height = prefs.getInt(KEY_HEIGHT, 175),
            sex = Sex.fromKey(prefs.getString(KEY_SEX, Sex.MALE.key)),
            goal = Goal.fromKey(prefs.getString(KEY_GOAL, Goal.LOSE.key)),
            startWeight = prefs.getInt(KEY_START, 0),
            targetWeight = prefs.getInt(KEY_TARGET, 0),
            dailyNorm = prefs.getInt(KEY_NORM, 2000),
            waterNorm = prefs.getString(KEY_WATER, "2.0")?.toDoubleOrNull() ?: 2.0
        )
    }

    fun saveProfile(profile: Profile) {
        prefs.edit {
            putString(KEY_NAME, profile.name)
            putInt(KEY_AGE, profile.age)
            putInt(KEY_HEIGHT, profile.height)
            putString(KEY_SEX, profile.sex.key)
            putString(KEY_GOAL, profile.goal.key)
            putInt(KEY_START, profile.startWeight)
            putInt(KEY_TARGET, profile.targetWeight)
            putInt(KEY_NORM, profile.dailyNorm)
            putString(KEY_WATER, profile.waterNorm.toString())
        }
    }

    // ---------- entries ----------

    fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun entries(date: String = today()): List<Entry> =
        rawEntries().filter { it.date == date }

    fun addEntry(entry: Entry) {
        val raw = prefs.getString(KEY_ENTRIES, "").orEmpty()
        val line = line(entry)
        prefs.edit { putString(KEY_ENTRIES, if (raw.isEmpty()) line else "$raw\n$line") }
    }

    /** Removes the last logged portion of [name] for [meal] today. Returns false when there is nothing to remove. */
    fun removeLastEntry(name: String, meal: Meal, date: String = today()): Boolean {
        val lines = prefs.getString(KEY_ENTRIES, "").orEmpty().lines().filter { it.isNotBlank() }
        val target = name.replace(";", ",")
        val index = lines.indexOfLast { line ->
            val f = line.split(";")
            f.size == 9 && f[0] == date && f[1] == meal.key && f[2] == target
        }
        if (index < 0) return false
        val keep = lines.toMutableList().apply { removeAt(index) }
        prefs.edit { putString(KEY_ENTRIES, keep.joinToString("\n")) }
        return true
    }

    fun clearToday() {
        val keep = rawEntries().filter { it.date != today() }
        prefs.edit { putString(KEY_ENTRIES, keep.joinToString("\n") { line(it) }) }
    }

    fun entriesByMeal(meal: Meal): List<Entry> = entries().filter { it.meal == meal }

    private fun line(entry: Entry): String = listOf(
        entry.date, entry.meal.key, entry.name.replace(";", ","),
        entry.grams.toString(), entry.kcal.toString(),
        entry.protein.toString(), entry.fat.toString(), entry.carbs.toString(),
        entry.timestamp.toString()
    ).joinToString(";")

    private fun rawEntries(): List<Entry> {
        val raw = prefs.getString(KEY_ENTRIES, "").orEmpty()
        if (raw.isBlank()) return emptyList()
        return raw.lines().mapNotNull { line ->
            val f = line.split(";")
            if (f.size != 9) return@mapNotNull null
            Entry(
                date = f[0],
                meal = Meal.fromKey(f[1]),
                name = f[2],
                grams = f[3].toIntOrNull() ?: 0,
                kcal = f[4].toIntOrNull() ?: 0,
                protein = f[5].toDoubleOrNull() ?: 0.0,
                fat = f[6].toDoubleOrNull() ?: 0.0,
                carbs = f[7].toDoubleOrNull() ?: 0.0,
                timestamp = f[8].toLongOrNull() ?: 0L
            )
        }
    }

    // ---------- custom products ----------

    fun customProducts(): List<Product> {
        val raw = prefs.getString(KEY_CUSTOM, "").orEmpty()
        if (raw.isBlank()) return emptyList()
        return raw.lines().mapNotNull { line ->
            val f = line.split(";")
            if (f.size != 6) return@mapNotNull null
            Product(
                id = f[0], name = f[1],
                kcal = f[2].toDoubleOrNull() ?: 0.0,
                protein = f[3].toDoubleOrNull() ?: 0.0,
                fat = f[4].toDoubleOrNull() ?: 0.0,
                carbs = f[5].toDoubleOrNull() ?: 0.0,
                isCustom = true
            )
        }
    }

    fun addCustomProduct(product: Product) {
        val raw = prefs.getString(KEY_CUSTOM, "").orEmpty()
        val line = listOf(
            product.id, product.name.replace(";", ","),
            product.kcal.toString(), product.protein.toString(),
            product.fat.toString(), product.carbs.toString()
        ).joinToString(";")
        prefs.edit { putString(KEY_CUSTOM, if (raw.isEmpty()) line else "$raw\n$line") }
    }
}
