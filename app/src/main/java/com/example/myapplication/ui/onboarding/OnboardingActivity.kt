package com.example.myapplication.ui.onboarding

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.databinding.ActivityOnboardingBinding
import com.example.myapplication.domain.model.ActivityLevel
import com.example.myapplication.domain.model.Gender
import com.example.myapplication.domain.model.Goal
import com.example.myapplication.ui.main.MainActivity
import com.example.myapplication.util.toast
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding
    private val viewModel: OnboardingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupObservers()
        setupStep1()
        setupStep2()
        setupStep3()
        setupStep4()
    }

    private fun setupObservers() {
        viewModel.currentStep.observe(this) { step -> showStep(step) }
        viewModel.saved.observe(this) { saved ->
            if (saved) {
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
        }
    }

    private fun showStep(step: Int) {
        binding.step1Layout.visibility = if (step == 0) View.VISIBLE else View.GONE
        binding.step2Layout.visibility = if (step == 1) View.VISIBLE else View.GONE
        binding.step3Layout.visibility = if (step == 2) View.VISIBLE else View.GONE
        binding.step4Layout.visibility = if (step == 3) View.VISIBLE else View.GONE

        binding.progressIndicator.progress = (step + 1) * 25
        binding.btnBack.visibility = if (step == 0) View.GONE else View.VISIBLE
        binding.btnNext.text = if (step == 3) "시작하기" else "다음"
    }

    private fun setupStep1() {
        binding.btnMale.setOnClickListener {
            viewModel.selectedGender.value = Gender.MALE
            binding.btnMale.isSelected = true
            binding.btnFemale.isSelected = false
        }
        binding.btnFemale.setOnClickListener {
            viewModel.selectedGender.value = Gender.FEMALE
            binding.btnFemale.isSelected = true
            binding.btnMale.isSelected = false
        }
        binding.btnNext.setOnClickListener { handleNext() }
        binding.btnBack.setOnClickListener { viewModel.prevStep() }
    }

    private fun setupStep2() {}  // EditTexts handled in handleNext

    private fun setupStep3() {
        binding.chipActivityLow.setOnClickListener {
            viewModel.selectedActivity.value = ActivityLevel.LOW
            updateActivityChips(0)
        }
        binding.chipActivityMedium.setOnClickListener {
            viewModel.selectedActivity.value = ActivityLevel.MEDIUM
            updateActivityChips(1)
        }
        binding.chipActivityHigh.setOnClickListener {
            viewModel.selectedActivity.value = ActivityLevel.HIGH
            updateActivityChips(2)
        }
    }

    private fun setupStep4() {
        binding.cardGoalLose.setOnClickListener {
            viewModel.selectedGoal.value = Goal.LOSE
            updateGoalCards(0)
        }
        binding.cardGoalMaintain.setOnClickListener {
            viewModel.selectedGoal.value = Goal.MAINTAIN
            updateGoalCards(1)
        }
        binding.cardGoalGain.setOnClickListener {
            viewModel.selectedGoal.value = Goal.GAIN
            updateGoalCards(2)
        }
    }

    private fun handleNext() {
        val step = viewModel.currentStep.value ?: 0
        when (step) {
            0 -> {
                if (viewModel.selectedGender.value == null) {
                    toast("성별을 선택해주세요")
                    return
                }
            }
            1 -> {
                val ageText = binding.etAge.text.toString()
                val heightText = binding.etHeight.text.toString()
                val weightText = binding.etWeight.text.toString()
                if (ageText.isBlank() || heightText.isBlank() || weightText.isBlank()) {
                    toast("모든 항목을 입력해주세요")
                    return
                }
                viewModel.age.value = ageText.toIntOrNull() ?: run { toast("올바른 나이를 입력해주세요"); return }
                viewModel.heightCm.value = heightText.toFloatOrNull() ?: run { toast("올바른 키를 입력해주세요"); return }
                viewModel.weightKg.value = weightText.toFloatOrNull() ?: run { toast("올바른 체중을 입력해주세요"); return }
            }
            2 -> {
                if (viewModel.selectedActivity.value == null) {
                    toast("활동량을 선택해주세요")
                    return
                }
            }
            3 -> {
                if (viewModel.selectedGoal.value == null) {
                    toast("목표를 선택해주세요")
                    return
                }
                viewModel.saveProfile()
                return
            }
        }
        viewModel.nextStep()
    }

    private fun updateActivityChips(selected: Int) {
        binding.chipActivityLow.isSelected = selected == 0
        binding.chipActivityMedium.isSelected = selected == 1
        binding.chipActivityHigh.isSelected = selected == 2
    }

    private fun updateGoalCards(selected: Int) {
        binding.cardGoalLose.isSelected = selected == 0
        binding.cardGoalMaintain.isSelected = selected == 1
        binding.cardGoalGain.isSelected = selected == 2
    }
}

