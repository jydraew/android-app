package com.example.myapplication.domain.model

enum class Gender {
    MALE, FEMALE
}

enum class ActivityLevel(val factor: Double, val label: String) {
    LOW(1.375, "낮음"),
    MEDIUM(1.55, "보통"),
    HIGH(1.725, "높음")
}

enum class Goal(val adjustment: Int, val label: String) {
    LOSE(-500, "체중 감량"),
    MAINTAIN(0, "체중 유지"),
    GAIN(300, "체중 증량")
}

enum class MealType(val label: String) {
    BREAKFAST("아침"),
    LUNCH("점심"),
    DINNER("저녁"),
    SNACK("간식")
}

