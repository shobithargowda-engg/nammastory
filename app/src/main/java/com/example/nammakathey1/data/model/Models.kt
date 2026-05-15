package com.example.nammakathey1.data.model

data class District(
    val id: String = "",
    val name: String = "",
    val nameKn: String = "",
    val emoji: String = ""
)

data class Hero(
    val id: String = "",
    val districtId: String = "",
    val name: String = "",
    val nameKn: String = "",
    val tagline: String = "",
    val taglineKn: String = "",
    val imageRes: String = "",
    val story: List<StoryPage> = emptyList(),
    val quiz: List<QuizQuestion> = emptyList(),
    val badge: Badge = Badge()
)

data class StoryPage(
    val pageNumber: Int = 0,
    val textEn: String = "",
    val textKn: String = ""
)

data class QuizQuestion(
    val question: String = "",
    val questionKn: String = "",
    val options: List<String> = emptyList(),
    val optionsKn: List<String> = emptyList(),
    val answerIndex: Int = 0
)

data class Badge(
    val id: String = "",
    val name: String = "",
    val nameKn: String = "",
    val emoji: String = ""
)
