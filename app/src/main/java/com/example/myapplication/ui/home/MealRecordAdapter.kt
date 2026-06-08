package com.example.myapplication.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.myapplication.databinding.ItemMealRecordBinding
import com.example.myapplication.domain.model.MealRecord
import com.example.myapplication.util.DateUtils
import com.example.myapplication.util.toKorean

class MealRecordAdapter(
    private val onDelete: (MealRecord) -> Unit
) : ListAdapter<MealRecord, MealRecordAdapter.ViewHolder>(DiffCallback) {

    inner class ViewHolder(private val binding: ItemMealRecordBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(record: MealRecord) {
            binding.tvFoodName.text = record.foodName
            binding.tvCalories.text = "${record.calories}kcal"
            binding.tvMealType.text = record.mealType.toKorean()
            binding.tvTime.text = DateUtils.formatTimestamp(record.timestamp)
            binding.tvNutrients.text = "탄 ${record.carbs.toInt()}g · 단 ${record.protein.toInt()}g · 지 ${record.fat.toInt()}g"
            record.imageUri?.let {
                binding.ivFood.load(it) { crossfade(true) }
            }
            binding.btnDelete.setOnClickListener { onDelete(record) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMealRecordBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    object DiffCallback : DiffUtil.ItemCallback<MealRecord>() {
        override fun areItemsTheSame(a: MealRecord, b: MealRecord) = a.id == b.id
        override fun areContentsTheSame(a: MealRecord, b: MealRecord) = a == b
    }
}

