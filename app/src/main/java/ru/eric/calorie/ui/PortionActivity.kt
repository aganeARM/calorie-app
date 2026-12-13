package ru.eric.calorie.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.appcompat.app.AppCompatActivity
import ru.eric.calorie.R
import ru.eric.calorie.data.CalorieStore
import ru.eric.calorie.data.ProductCatalog
import ru.eric.calorie.databinding.ActivityPortionBinding
import ru.eric.calorie.domain.Entry
import ru.eric.calorie.domain.Meal
import ru.eric.calorie.domain.Nutrition
import ru.eric.calorie.domain.Product

class PortionActivity : AppCompatActivity() {

    private var _binding: ActivityPortionBinding? = null
    private val binding get() = _binding!!

    private lateinit var product: Product
    private var meal: Meal = Meal.LUNCH

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityPortionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        CalorieStore.init(this)
        meal = Meal.fromKey(intent.getStringExtra(EXTRA_MEAL))

        val productId = intent.getStringExtra(EXTRA_PRODUCT_ID)
        val found = (ProductCatalog.products + CalorieStore.customProducts())
            .firstOrNull { it.id == productId }
        if (found == null) {
            finish()
            return
        }
        product = found

        binding.tvMeal.text = getString(Ui.mealTitleRes(meal))
        binding.tvProduct.text = product.name
        binding.tvPer100.text = getString(R.string.product_per100_format, NutritionKcal.of(product))
        binding.btnAdd.text = getString(
            R.string.portion_add_format,
            getString(Ui.mealTitleRes(meal)).lowercase()
        )

        binding.btnBack.setOnClickListener { finish() }
        binding.btnAdd.setOnClickListener { add() }

        binding.etGrams.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = update()
            override fun afterTextChanged(s: Editable?) = Unit
        })

        update()
    }

    private fun grams(): Int = binding.etGrams.text?.toString()?.trim()?.toIntOrNull() ?: 0

    private fun update() {
        val g = grams()
        binding.tvTotalKcal.text = getString(R.string.kcal_short, Nutrition.kcal(product.kcal, g))
        binding.tvMacros.text = Ui.macrosText(
            this,
            Nutrition.scalePer100(product.protein, g),
            Nutrition.scalePer100(product.fat, g),
            Nutrition.scalePer100(product.carbs, g)
        )
    }

    private fun add() {
        val g = grams()
        if (!Nutrition.isValidGrams(g)) {
            binding.etGrams.error = getString(R.string.portion_error)
            return
        }

        CalorieStore.addEntry(
            Entry(
                date = CalorieStore.today(),
                meal = meal,
                name = product.name,
                grams = g,
                kcal = Nutrition.kcal(product.kcal, g),
                protein = Nutrition.scalePer100(product.protein, g),
                fat = Nutrition.scalePer100(product.fat, g),
                carbs = Nutrition.scalePer100(product.carbs, g),
                timestamp = System.currentTimeMillis()
            )
        )

        startActivity(
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        )
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

    companion object {
        const val EXTRA_PRODUCT_ID = "extra_product_id"
        const val EXTRA_MEAL = "extra_meal"
    }
}
