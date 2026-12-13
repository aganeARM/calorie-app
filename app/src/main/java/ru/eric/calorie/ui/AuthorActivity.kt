package ru.eric.calorie.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import ru.eric.calorie.databinding.ActivityAuthorBinding

class AuthorActivity : AppCompatActivity() {

    private var _binding: ActivityAuthorBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityAuthorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }
        binding.btnClose.setOnClickListener { finish() }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
