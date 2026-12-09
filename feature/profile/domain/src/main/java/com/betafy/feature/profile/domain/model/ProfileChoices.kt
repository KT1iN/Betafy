package com.betafy.feature.profile.domain.model

object ProfileChoices {
    val experienceLevels = listOf(
        "Нет опыта",
        "До 1 года",
        "1–3 года",
        "Больше 3 лет"
    )
    val languages = listOf(
        "Русский",
        "English"
    )
    val cooperationTypes = listOf(
        "бартер",
        "бесплатно",
        "платно"
    )
    val copyrightTypes = listOf("ориджинал", "фанфик")
    const val PAID = "платно"
}
