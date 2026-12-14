package ru.eric.calorie.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import ru.eric.calorie.R
import ru.eric.calorie.data.CalorieStore
import ru.eric.calorie.data.ProductCatalog
import ru.eric.calorie.databinding.ActivitySearchBinding
import ru.eric.calorie.domain.Meal
import ru.eric.calorie.domain.Product

class SearchActivity : AppCompatActivity() {

    private var _binding: ActivitySearchBinding? = null
    private val binding get() = _binding!!

    private var meal: Meal = Meal.LUNCH

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        CalorieStore.init(this)
        meal = Meal.fromKey(intent.getStringExtra(EXTRA_MEAL))

        binding.tvMeal.text = getString(Ui.mealTitleRes(meal))
        binding.btnBack.setOnClickListener { finish() }
        binding.btnCustom.setOnClickListener {
            startActivity(
                Intent(this, CustomProductActivity::class.java)
                    .putExtra(CustomProductActivity.EXTRA_MEAL, meal.key)
            )
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = render()
            override fun afterTextChanged(s: Editable?) = Unit
        })
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        val query = binding.etSearch.text?.toString().orEmpty()
        val list = ProductCatalog.search(query, CalorieStore.customProducts())

        binding.listResults.removeAllViews()
        binding.tvEmpty.isVisible = list.isEmpty()
        list.forEach { binding.listResults.addView(row(it)) }
    }

    private fun row(product: Product): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundResource(R.drawable.bg_card)
            val h = dp(11)
            val w = dp(14)
            setPadding(w, h, w, h)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(6) }
            isClickable = true
            setOnClickListener { openPortion(product) }
        }

        val texts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        texts.addView(TextView(this).apply {
            text = product.name
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setTextColor(getColor(R.color.text))
        })

        texts.addView(TextView(this).apply {
            text = getString(R.string.product_per100_format, NutritionKcal.of(product))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            setTextColor(getColor(R.color.text_muted))
        })

        row.addView(texts)
        row.addView(TextView(this).apply {
            text = getString(R.string.minus_symbol)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            setTextColor(getColor(R.color.danger))
            setPadding(dp(8), 0, dp(8), 0)
            isClickable = true
            setOnClickListener { removeLast(product) }
        })
        row.addView(TextView(this).apply {
            text = getString(R.string.plus_symbol)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            setTextColor(getColor(R.color.accent_dark))
            setPadding(dp(8), 0, 0, 0)
        })
        return row
    }

    private fun removeLast(product: Product) {
        val removed = CalorieStore.removeLastEntry(product.name, meal)
        val message = if (removed) {
            getString(R.string.removed_format, product.name)
        } else {
            getString(R.string.nothing_to_remove)
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun openPortion(product: Product) {
        startActivity(
            Intent(this, PortionActivity::class.java)
                .putExtra(PortionActivity.EXTRA_PRODUCT_ID, product.id)
                .putExtra(PortionActivity.EXTRA_MEAL, meal.key)
        )
    }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), resources.displayMetrics).toInt()

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

    companion object {
        const val EXTRA_MEAL = "extra_meal"
    }
}

/** Kcal per 100 g as an integer, used in list rows. */
object NutritionKcal {
    fun of(product: Product): Int = Math.round(product.kcal).toInt()
}
