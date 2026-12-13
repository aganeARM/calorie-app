package ru.eric.calorie.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import ru.eric.calorie.R
import ru.eric.calorie.data.CalorieStore
import ru.eric.calorie.databinding.ActivityCustomBinding
import ru.eric.calorie.domain.Meal
import ru.eric.calorie.domain.Product

class CustomProductActivity : AppCompatActivity() {

    private var _binding: ActivityCustomBinding? = null
    private val binding get() = _binding!!

    private var meal: Meal = Meal.LUNCH

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityCustomBinding.inflate(layoutInflater)
        setContentView(binding.root)

        CalorieStore.init(this)
        meal = Meal.fromKey(intent.getStringExtra(EXTRA_MEAL))

        binding.btnBack.setOnClickListener { finish() }
        binding.btnSave.setOnClickListener { save() }
    }

    private fun save() {
        val name = binding.etName.text?.toString()?.trim().orEmpty()
        val kcal = binding.etKcal.text?.toString()?.trim()?.toDoubleOrNull()

        if (name.isEmpty() || kcal == null || kcal <= 0.0) {
            binding.tilName.error = getString(R.string.custom_error)
            return
        }
        binding.tilName.error = null

        val product = Product(
            id = "custom_${System.currentTimeMillis()}",
            name = name,
            kcal = kcal,
            protein = binding.etProtein.text?.toString()?.trim()?.toDoubleOrNull() ?: 0.0,
            fat = binding.etFat.text?.toString()?.trim()?.toDoubleOrNull() ?: 0.0,
            carbs = binding.etCarbs.text?.toString()?.trim()?.toDoubleOrNull() ?: 0.0,
            isCustom = true
        )
        CalorieStore.addCustomProduct(product)

        startActivity(
            Intent(this, PortionActivity::class.java)
                .putExtra(PortionActivity.EXTRA_PRODUCT_ID, product.id)
                .putExtra(PortionActivity.EXTRA_MEAL, meal.key)
        )
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

    companion object {
        const val EXTRA_MEAL = "extra_meal"
    }
}
