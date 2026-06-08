package com.example.myapplication.ui.home

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.myapplication.databinding.FragmentHomeBinding
import com.example.myapplication.ui.camera.CameraActivity
import com.example.myapplication.util.DateUtils
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by viewModels()
    private lateinit var mealAdapter: MealRecordAdapter


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupChart()
        setupFab()
        observeData()
        binding.tvGreeting.text = DateUtils.getTodayGreeting()
    }

    private fun setupRecyclerView() {
        mealAdapter = MealRecordAdapter { meal ->
            viewModel.deleteMeal(meal)
        }
        binding.rvMeals.adapter = mealAdapter
    }

    private fun setupChart() {
        binding.pieChart.apply {
            setUsePercentValues(false)
            description.isEnabled = false
            isDrawHoleEnabled = true
            holeRadius = 70f
            setHoleColor(Color.TRANSPARENT)
            setDrawEntryLabels(false)
            legend.isEnabled = false
            isRotationEnabled = false
        }
    }

    private fun updateChart(consumed: Int, goal: Int) {
        val remaining = maxOf(0, goal - consumed)
        val entries = listOf(
            PieEntry(consumed.toFloat(), "섭취"),
            PieEntry(remaining.toFloat(), "남은양")
        )
        val dataSet = PieDataSet(entries, "").apply {
            colors = listOf(
                Color.parseColor("#2E9D4F"),
                Color.parseColor("#E8F5E9")
            )
            sliceSpace = 0f
            setDrawValues(false)
        }
        binding.pieChart.data = PieData(dataSet)
        binding.pieChart.invalidate()
        binding.tvCaloriesConsumed.text = "$consumed"
        binding.tvCaloriesGoal.text = "/ ${goal}kcal"
        val percentage = if (goal > 0) consumed * 100 / goal else 0
        binding.tvCaloriesPercent.text = "${percentage}%"
    }

    private fun setupFab() {
        binding.fabCamera.setOnClickListener {
            startActivity(Intent(requireContext(), CameraActivity::class.java))
        }
    }

    private fun observeData() {
        viewModel.todayMeals.observe(viewLifecycleOwner) { meals ->
            mealAdapter.submitList(meals)
            viewModel.updateConsumedCalories(meals)
            binding.tvEmptyMeals.visibility = if (meals.isEmpty()) View.VISIBLE else View.GONE
        }
        viewModel.consumedCalories.observe(viewLifecycleOwner) { consumed ->
            val goal = viewModel.goalCalories.value ?: 2000
            updateChart(consumed, goal)
        }
        viewModel.goalCalories.observe(viewLifecycleOwner) { goal ->
            val consumed = viewModel.consumedCalories.value ?: 0
            updateChart(consumed, goal)
        }
        viewModel.streak.observe(viewLifecycleOwner) { streak ->
            binding.tvStreak.text = "${streak}일"
            binding.tvStreakLabel.text = if (streak > 0) "연속 기록 중! 🔥" else "오늘부터 시작해요"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

