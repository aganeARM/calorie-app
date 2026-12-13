package ru.eric.calorie.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import ru.eric.calorie.R
import ru.eric.calorie.data.CalorieStore
import ru.eric.calorie.databinding.ActivityOnboardingBinding
import ru.eric.calorie.domain.Goal
import ru.eric.calorie.domain.Nutrition
import ru.eric.calorie.domain.Profile
import ru.eric.calorie.domain.Sex
import java.util.Locale

class OnboardingActivity : AppCompatActivity() {

    private var _binding: ActivityOnboardingBinding? = null
    private val binding get() = _binding!!

    private var isEdit = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        CalorieStore.init(this)
        isEdit = intent.getBooleanExtra(EXTRA_EDIT, false)

        if (isEdit) {
            binding.tvTitle.setText(R.string.onboarding_edit_title)
            binding.btnStart.setText(R.string.onboarding_save)
        }

        val profile = CalorieStore.profile()
        if (profile != null) {
            binding.etName.setText(profile.name)
            binding.etAge.setText(String.format(Locale.getDefault(), "%d", profile.age))
            binding.etHeight.setText(String.format(Locale.getDefault(), "%d", profile.height))
            binding.etWeight.setText(String.format(Locale.getDefault(), "%d", profile.startWeight))
            binding.etTarget.setText(String.format(Locale.getDefault(), "%d", profile.targetWeight))
            binding.toggleSex.check(
                if (profile.sex == Sex.FEMALE) R.id.btn_female else R.id.btn_male
            )
            binding.toggleGoal.check(
                when (profile.goal) {
                    Goal.LOSE -> R.id.btn_lose
                    Goal.KEEP -> R.id.btn_keep
                    Goal.GAIN -> R.id.btn_gain
                }
            )
        } else {
            binding.etAge.setText(String.format(Locale.getDefault(), "%d", 20))
            binding.etHeight.setText(String.format(Locale.getDefault(), "%d", 175))
            binding.etWeight.setText(String.format(Locale.getDefault(), "%d", 75))
            binding.etTarget.setText(String.format(Locale.getDefault(), "%d", 70))
            binding.toggleSex.check(R.id.btn_male)
            binding.toggleGoal.check(R.id.btn_lose)
        }

        listOf(binding.etAge, binding.etHeight, binding.etWeight, binding.etTarget).forEach { field ->
            field.doAfterTextChanged { updateNorm() }
        }
        binding.toggleSex.addOnButtonCheckedListener { _, _, _ -> updateNorm() }
        binding.toggleGoal.addOnButtonCheckedListener { _, _, _ -> updateNorm() }

        binding.btnStart.setOnClickListener { save() }
        updateNorm()
    }

    private fun sex(): Sex =
        if (binding.toggleSex.checkedButtonId == R.id.btn_female) Sex.FEMALE else Sex.MALE

    private fun goal(): Goal = when (binding.toggleGoal.checkedButtonId) {
        R.id.btn_keep -> Goal.KEEP
        R.id.btn_gain -> Goal.GAIN
        else -> Goal.LOSE
    }

    private fun number(field: android.widget.EditText?): Int? =
        field?.text?.toString()?.trim()?.toIntOrNull()

    private fun updateNorm() {
        val weight = number(binding.etWeight)
        val height = number(binding.etHeight)
        val age = number(binding.etAge)

        val valid = Nutrition.isValidWeight(weight) &&
            Nutrition.isValidHeight(height) &&
            Nutrition.isValidAge(age)

        binding.tvNorm.text = if (valid) {
            Nutrition.dailyNorm(sex(), weight!!, height!!, age!!, goal()).toString()
        } else {
            getString(R.string.norm_placeholder)
        }
    }

    private fun save() {
        val name = binding.etName.text?.toString()?.trim().orEmpty()
        val age = number(binding.etAge)
        val height = number(binding.etHeight)
        val weight = number(binding.etWeight)
        val target = number(binding.etTarget)

        binding.tilName.error = if (Nutrition.isValidName(name)) null else getString(R.string.error_name)
        binding.tilAge.error = if (Nutrition.isValidAge(age)) null else getString(R.string.error_age)
        binding.tilHeight.error = if (Nutrition.isValidHeight(height)) null else getString(R.string.error_height)
        binding.tilWeight.error = if (Nutrition.isValidWeight(weight)) null else getString(R.string.onboarding_error)
        binding.tilTarget.error = if (Nutrition.isValidWeight(target)) null else getString(R.string.onboarding_error)

        val valid = Nutrition.isValidName(name) &&
            Nutrition.isValidAge(age) &&
            Nutrition.isValidHeight(height) &&
            Nutrition.isValidWeight(weight) &&
            Nutrition.isValidWeight(target)
        if (!valid) return

        val sex = sex()
        val goal = goal()
        val profile = Profile(
            name = name,
            age = age!!,
            height = height!!,
            sex = sex,
            goal = goal,
            startWeight = weight!!,
            targetWeight = target!!,
            dailyNorm = Nutrition.dailyNorm(sex, weight, height, age, goal),
            waterNorm = Nutrition.waterNorm(weight)
        )
        CalorieStore.saveProfile(profile)

        if (!isEdit) {
            startActivity(Intent(this, MainActivity::class.java))
        }
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

    companion object {
        const val EXTRA_EDIT = "extra_edit"
    }
}
