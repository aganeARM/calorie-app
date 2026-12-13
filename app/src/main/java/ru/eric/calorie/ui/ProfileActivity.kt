package ru.eric.calorie.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import ru.eric.calorie.R
import ru.eric.calorie.data.CalorieStore
import ru.eric.calorie.databinding.ActivityProfileBinding
import ru.eric.calorie.domain.Nutrition

class ProfileActivity : AppCompatActivity() {

    private var _binding: ActivityProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        CalorieStore.init(this)

        binding.btnHelp.setOnClickListener {
            startActivity(Intent(this, HelpActivity::class.java))
        }
        binding.btnEdit.setOnClickListener {
            startActivity(
                Intent(this, OnboardingActivity::class.java)
                    .putExtra(OnboardingActivity.EXTRA_EDIT, true)
            )
        }
        binding.navMain.setOnClickListener {
            startActivity(
                Intent(this, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            )
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        val profile = CalorieStore.profile() ?: return
        val total = CalorieStore.entries().sumOf { it.kcal }

        binding.tvName.text = profile.name

        binding.tvGoal.text = getString(
            R.string.profile_goal_format,
            getString(
                when (profile.goal) {
                    ru.eric.calorie.domain.Goal.LOSE -> R.string.goal_lose
                    ru.eric.calorie.domain.Goal.KEEP -> R.string.goal_keep
                    ru.eric.calorie.domain.Goal.GAIN -> R.string.goal_gain_short
                }
            )
        )

        binding.tvWeights.text = getString(
            R.string.profile_weights_format,
            profile.startWeight,
            profile.targetWeight
        )

        binding.tvToday.text = getString(R.string.kcal_short, total)
        binding.tvNorm.text = getString(R.string.kcal_short, profile.dailyNorm)
        binding.tvRemaining.text = getString(
            R.string.kcal_short,
            Nutrition.remaining(total, profile.dailyNorm)
        )
        binding.tvWater.text = getString(
            R.string.profile_water_format,
            Ui.round1(profile.waterNorm)
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
