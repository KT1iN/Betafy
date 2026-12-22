package com.betafy.common

import java.text.NumberFormat
import java.util.Locale

object ReadingTime {
    // Rounded estimate between adult silent-reading rates for nonfiction and fiction.
    // https://doi.org/10.1016/j.jml.2019.104047
    const val WORDS_PER_MINUTE = 250

    fun hours(wordCount: Long): Double =
        wordCount.coerceAtLeast(0).toDouble() / WORDS_PER_MINUTE / 60

    fun hoursLabel(wordCount: Number?): String {
        val count = wordCount?.toLong() ?: return ""
        if (count <= 0) return ""
        val hours = hours(count)
        if (hours < 0.1) return "< 0,1 ч"
        val number = NumberFormat.getNumberInstance(Locale.forLanguageTag("ru-RU")).apply {
            maximumFractionDigits = 1
        }.format(hours)
        return "$number ч"
    }

    fun label(wordCount: Number?): String {
        val time = hoursLabel(wordCount)
        if (time.isEmpty()) return ""
        return if (time.startsWith("<")) "$time чтения" else "≈ $time чтения"
    }

    fun limitLabel(wordCount: Number?): String {
        val time = hoursLabel(wordCount)
        if (time.isEmpty()) return "Время не указано"
        return if (time.startsWith("<")) "$time чтения" else "До $time чтения"
    }

    fun inputHint(value: String): String {
        val estimate = label(value.toLongOrNull())
        return if (estimate.isEmpty()) "Оценка при $WORDS_PER_MINUTE слов/мин"
        else "$estimate · $WORDS_PER_MINUTE слов/мин"
    }
}
