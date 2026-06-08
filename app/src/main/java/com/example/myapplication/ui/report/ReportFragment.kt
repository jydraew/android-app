package com.example.myapplication.ui.report

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.myapplication.databinding.FragmentReportBinding
import com.example.myapplication.domain.model.WeeklyReport
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ReportFragment : Fragment() {

    private var _binding: FragmentReportBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ReportViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentReportBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupBarChart()
        setupPieChart()
        observeData()
    }

    private fun setupBarChart() {
        binding.barChart.apply {
            description.isEnabled = false
            setDrawGridBackground(false)
            setFitBars(true)
            legend.isEnabled = false
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                granularity = 1f
            }
            axisLeft.apply {
                setDrawGridLines(true)
                axisMinimum = 0f
            }
            axisRight.isEnabled = false
        }
    }

    private fun setupPieChart() {
        binding.pieChartMacros.apply {
            description.isEnabled = false
            isDrawHoleEnabled = true
            holeRadius = 60f
            setHoleColor(Color.TRANSPARENT)
            setDrawEntryLabels(true)
            legend.isEnabled = true
        }
    }

    private fun updateBarChart(report: WeeklyReport) {
        val entries = report.dailyCalories.mapIndexed { i, d ->
            BarEntry(i.toFloat(), d.calories.toFloat())
        }
        val dataSet = BarDataSet(entries, "칼로리").apply {
            color = Color.parseColor("#2E9D4F")
            valueTextColor = Color.GRAY
            valueTextSize = 10f
        }
        val labels = report.dailyCalories.map { it.date }
        binding.barChart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        binding.barChart.data = BarData(dataSet).apply { barWidth = 0.5f }
        binding.barChart.invalidate()
    }

    private fun updatePieChart(report: WeeklyReport) {
        val total = report.avgCarbs + report.avgProtein + report.avgFat
        if (total == 0f) return

        val entries = listOf(
            PieEntry(report.avgCarbs / total * 100, "탄수화물"),
            PieEntry(report.avgProtein / total * 100, "단백질"),
            PieEntry(report.avgFat / total * 100, "지방")
        )
        val dataSet = PieDataSet(entries, "영양소 비율").apply {
            colors = listOf(
                Color.parseColor("#4CAF50"),
                Color.parseColor("#2196F3"),
                Color.parseColor("#FF9800")
            )
            valueTextSize = 12f
            valueTextColor = Color.WHITE
        }
        binding.pieChartMacros.data = PieData(dataSet)
        binding.pieChartMacros.invalidate()
    }

    private fun observeData() {
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }
        viewModel.report.observe(viewLifecycleOwner) { report ->
            report ?: return@observe
            updateBarChart(report)
            updatePieChart(report)

            binding.tvAvgCalories.text = "${report.avgCalories}kcal"
            binding.tvAchievementRate.text = "달성률 ${report.achievementRate.toInt()}%"
            binding.tvAvgCarbs.text = "${report.avgCarbs.toInt()}g"
            binding.tvAvgProtein.text = "${report.avgProtein.toInt()}g"
            binding.tvAvgFat.text = "${report.avgFat.toInt()}g"
            binding.tvAiComment.text = report.aiComment

            val topFoodsText = report.topFoods.mapIndexed { i, (name, count) ->
                "${i + 1}위  $name  (${count}회)"
            }.joinToString("\n")
            binding.tvTopFoods.text = topFoodsText.ifEmpty { "기록된 식사가 없어요" }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

