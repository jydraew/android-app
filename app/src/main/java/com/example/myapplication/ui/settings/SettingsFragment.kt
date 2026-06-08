package com.example.myapplication.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.myapplication.databinding.FragmentSettingsBinding
import com.example.myapplication.domain.model.ActivityLevel
import com.example.myapplication.domain.model.Gender
import com.example.myapplication.domain.model.Goal
import com.example.myapplication.util.toast
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SettingsViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupSpinners()
        observeData()
        binding.btnSaveProfile.setOnClickListener { saveProfile() }
    }

    private fun setupSpinners() {
        val activityLabels = ActivityLevel.values().map { it.label }
        binding.spinnerActivity.adapter = ArrayAdapter(
            requireContext(), android.R.layout.simple_spinner_item, activityLabels
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        val goalLabels = Goal.values().map { it.label }
        binding.spinnerGoal.adapter = ArrayAdapter(
            requireContext(), android.R.layout.simple_spinner_item, goalLabels
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
    }

    private fun observeData() {
        viewModel.userProfile.observe(viewLifecycleOwner) { profile ->
            profile ?: return@observe
            binding.rgGender.check(
                if (profile.gender == Gender.MALE) binding.rbMale.id else binding.rbFemale.id
            )
            binding.etAge.setText(profile.age.toString())
            binding.etHeight.setText(profile.heightCm.toString())
            binding.etWeight.setText(profile.weightKg.toString())
            binding.spinnerActivity.setSelection(ActivityLevel.values().indexOf(profile.activityLevel))
            binding.spinnerGoal.setSelection(Goal.values().indexOf(profile.goal))
        }
        viewModel.tdee.observe(viewLifecycleOwner) { kcal ->
            binding.tvDailyGoal.text = "일일 권장 칼로리: ${kcal}kcal"
        }
        viewModel.saved.observe(viewLifecycleOwner) { saved ->
            if (saved) {
                toast("프로필이 저장되었습니다")
                viewModel.saved.value = false
            }
        }
    }

    private fun saveProfile() {
        val gender = if (binding.rbMale.isChecked) Gender.MALE else Gender.FEMALE
        val age = binding.etAge.text.toString().toIntOrNull() ?: run { toast("나이를 입력해주세요"); return }
        val height = binding.etHeight.text.toString().toFloatOrNull() ?: run { toast("키를 입력해주세요"); return }
        val weight = binding.etWeight.text.toString().toFloatOrNull() ?: run { toast("체중을 입력해주세요"); return }
        val activity = ActivityLevel.values()[binding.spinnerActivity.selectedItemPosition]
        val goal = Goal.values()[binding.spinnerGoal.selectedItemPosition]
        viewModel.saveProfile(gender, age, height, weight, activity, goal)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

