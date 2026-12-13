package ru.eric.calorie.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import ru.eric.calorie.databinding.ActivityHelpBinding

class HelpActivity : AppCompatActivity() {

    private var _binding: ActivityHelpBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityHelpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }
        binding.btnOk.setOnClickListener { finish() }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
