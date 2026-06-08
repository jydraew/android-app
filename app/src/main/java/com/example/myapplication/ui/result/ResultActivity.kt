package com.example.myapplication.ui.result

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import coil.load
import com.example.myapplication.databinding.ActivityResultBinding
import com.example.myapplication.domain.model.MealType
import com.example.myapplication.util.toast
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ResultActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultBinding
    private val viewModel: ResultViewModel by viewModels()
    private var selectedMealType = MealType.LUNCH

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadIntentData()
        setupMealTypeSpinner()
        setupButtons()
        observeState()
    }

    private fun loadIntentData() {
        val foodName = intent.getStringExtra(EXTRA_FOOD_NAME) ?: ""
        val calories = intent.getIntExtra(EXTRA_CALORIES, 0)
        val carbs = intent.getFloatExtra(EXTRA_CARBS, 0f)
        val protein = intent.getFloatExtra(EXTRA_PROTEIN, 0f)
        val fat = intent.getFloatExtra(EXTRA_FAT, 0f)
        val imageUri = intent.getStringExtra(EXTRA_IMAGE_URI)
        val confidence = intent.getFloatExtra(EXTRA_CONFIDENCE, 0f)

        binding.etFoodName.setText(foodName)
        binding.etCalories.setText(calories.toString())
        binding.tvCarbs.text = "${carbs.toInt()}g"
        binding.tvProtein.text = "${protein.toInt()}g"
        binding.tvFat.text = "${fat.toInt()}g"
        binding.tvConfidence.text = "인식 정확도: ${(confidence * 100).toInt()}%"

        imageUri?.let {
            binding.ivFood.load(it) { crossfade(true) }
        }
    }

    private fun setupMealTypeSpinner() {
        val mealTypes = MealType.values().map { it.label }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, mealTypes)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerMealType.adapter = adapter
        binding.spinnerMealType.setSelection(1) // 점심 기본값

        binding.spinnerMealType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, pos: Int, id: Long) {
                selectedMealType = MealType.values()[pos]
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun setupButtons() {
        binding.btnSave.setOnClickListener {
            val foodName = binding.etFoodName.text.toString().trim()
            val calories = binding.etCalories.text.toString().toIntOrNull()

            if (foodName.isBlank()) { toast("음식 이름을 입력해주세요"); return@setOnClickListener }
            if (calories == null) { toast("칼로리를 입력해주세요"); return@setOnClickListener }

            val imageUri = intent.getStringExtra(EXTRA_IMAGE_URI)
            viewModel.saveMeal(
                foodName = foodName,
                calories = calories,
                carbs = intent.getFloatExtra(EXTRA_CARBS, 0f),
                protein = intent.getFloatExtra(EXTRA_PROTEIN, 0f),
                fat = intent.getFloatExtra(EXTRA_FAT, 0f),
                mealType = selectedMealType,
                imageUri = imageUri
            )
        }
        binding.btnBack.setOnClickListener { finish() }
    }

    private fun observeState() {
        viewModel.saved.observe(this) { saved ->
            if (saved) {
                toast("식사가 저장되었습니다! 🎉")
                finish()
            }
        }
        viewModel.error.observe(this) { err ->
            err?.let { toast("저장 실패: $it") }
        }
    }

    companion object {
        const val EXTRA_FOOD_NAME = "extra_food_name"
        const val EXTRA_CALORIES = "extra_calories"
        const val EXTRA_CARBS = "extra_carbs"
        const val EXTRA_PROTEIN = "extra_protein"
        const val EXTRA_FAT = "extra_fat"
        const val EXTRA_IMAGE_URI = "extra_image_uri"
        const val EXTRA_CONFIDENCE = "extra_confidence"
    }
}

