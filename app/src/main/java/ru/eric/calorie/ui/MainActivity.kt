package ru.eric.calorie.ui

import android.content.Intent
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.StyleSpan
import android.graphics.Typeface
import android.util.TypedValue
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import ru.eric.calorie.R
import ru.eric.calorie.data.CalorieStore
import ru.eric.calorie.data.SnackItem
import ru.eric.calorie.data.Snacks
import ru.eric.calorie.databinding.ActivityMainBinding
import ru.eric.calorie.domain.Entry
import ru.eric.calorie.domain.Meal
import ru.eric.calorie.domain.Nutrition

class MainActivity : AppCompatActivity() {

    private var _binding: ActivityMainBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        CalorieStore.init(this)
        if (!CalorieStore.hasProfile()) {
            startActivity(Intent(this, OnboardingActivity::class.java))
            finish()
            return
        }

        binding.tvDate.text = Ui.todayTitle()
        binding.btnInfo.setOnClickListener {
            startActivity(Intent(this, AuthorActivity::class.java))
        }
        binding.btnAddBreakfast.setOnClickListener { openSearch(Meal.BREAKFAST) }
        binding.btnAddLunch.setOnClickListener { openSearch(Meal.LUNCH) }
        binding.btnAddDinner.setOnClickListener { openSearch(Meal.DINNER) }

        binding.navProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
        binding.btnReset.setOnClickListener { confirmReset() }

        buildSnacks()
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun buildSnacks() {
        binding.snacksContainer.removeAllViews()
        Snacks.all.forEach { snack -> binding.snacksContainer.addView(snackChip(snack)) }
    }

    private fun snackChip(snack: SnackItem): TextView {
        val chip = TextView(this)
        val text = SpannableStringBuilder("${snack.name} ${snack.kcal}")
        text.setSpan(
            StyleSpan(Typeface.BOLD),
            snack.name.length + 1,
            text.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        chip.text = text
        chip.isSingleLine = true
        chip.maxLines = 1
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
        chip.setTextColor(getColor(R.color.text))
        chip.setBackgroundResource(R.drawable.bg_chip)
        val h = dp(7)
        val w = dp(10)
        chip.setPadding(w, h, w, h)
        val lp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        lp.marginEnd = dp(6)
        lp.bottomMargin = dp(6)
        chip.layoutParams = lp
        chip.setOnClickListener { addSnack(snack) }
        return chip
    }

    private fun addSnack(snack: SnackItem) {
        CalorieStore.addEntry(
            Entry(
                date = CalorieStore.today(),
                meal = Meal.SNACK,
                name = snack.name,
                grams = 100,
                kcal = snack.kcal,
                protein = snack.protein,
                fat = snack.fat,
                carbs = snack.carbs,
                timestamp = System.currentTimeMillis()
            )
        )
        render()
    }

    private fun openSearch(meal: Meal) {
        startActivity(
            Intent(this, SearchActivity::class.java)
                .putExtra(SearchActivity.EXTRA_MEAL, meal.key)
        )
    }

    private fun confirmReset() {
        AlertDialog.Builder(this)
            .setTitle(R.string.reset_title)
            .setMessage(R.string.reset_message)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.reset_confirm) { _, _ ->
                CalorieStore.clearToday()
                render()
            }
            .show()
    }

    private fun render() {
        val entries = CalorieStore.entries()
        val total = entries.sumOf { it.kcal }
        val norm = CalorieStore.profile()?.dailyNorm ?: Nutrition.DEFAULT_NORM
        val over = Nutrition.isOverLimit(total, norm)

        binding.tvTotal.text = getString(R.string.total_format, total, norm)
        binding.tvRemaining.text = if (over) {
            getString(R.string.over_format, Nutrition.excess(total, norm))
        } else {
            getString(R.string.remaining_format, Nutrition.remaining(total, norm))
        }

        binding.tvTotal.setTextColor(getColor(if (over) R.color.danger else R.color.text))
        binding.totalContainer.setBackgroundResource(
            if (over) R.drawable.bg_total_over else R.drawable.bg_total_normal
        )
        binding.tvWarning.isVisible = over

        binding.tvMacros.text = Ui.macrosText(
            this,
            entries.sumOf { it.protein },
            entries.sumOf { it.fat },
            entries.sumOf { it.carbs }
        )

        bindMeal(binding.tvBreakfast, Meal.BREAKFAST)
        bindMeal(binding.tvLunch, Meal.LUNCH)
        bindMeal(binding.tvDinner, Meal.DINNER)

        binding.btnReset.isEnabled = total > 0
        binding.btnReset.alpha = if (total > 0) 1f else 0.4f
    }

    private fun bindMeal(label: TextView, meal: Meal) {
        val sum = CalorieStore.entriesByMeal(meal).sumOf { it.kcal }
        label.text = if (sum > 0) {
            getString(R.string.meal_sum_format, getString(Ui.mealTitleRes(meal)), sum)
        } else {
            getString(Ui.mealTitleRes(meal))
        }
    }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), resources.displayMetrics).toInt()

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
