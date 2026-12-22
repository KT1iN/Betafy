package com.betafy.common

import org.junit.Assert.assertEquals
import org.junit.Test

class ReadingTimeTest {
    @Test fun convertsWordsToHoursAtTheDocumentedSpeed() {
        assertEquals(1.0, ReadingTime.hours(15_000), 0.0001)
        assertEquals(8.0, ReadingTime.hours(120_000), 0.0001)
        assertEquals("≈ 5,3 ч чтения", ReadingTime.label(80_000))
    }

    @Test fun handlesMissingZeroAndNegativeVolumesWithoutShowingZeroHours() {
        assertEquals("", ReadingTime.label(null))
        assertEquals("", ReadingTime.label(0))
        assertEquals("", ReadingTime.label(-1))
        assertEquals("Время не указано", ReadingTime.limitLabel(0))
        assertEquals("Оценка при 250 слов/мин", ReadingTime.inputHint(""))
        assertEquals("Оценка при 250 слов/мин", ReadingTime.inputHint("999999999999999999999999"))
    }

    @Test fun preservesSmallPositiveDurationsAndFormatsReaderLimits() {
        assertEquals("< 0,1 ч чтения", ReadingTime.label(1))
        assertEquals("≈ 0,1 ч чтения", ReadingTime.label(1500))
        assertEquals("До 20 ч чтения", ReadingTime.limitLabel(300_000))
        assertEquals("≈ 1 ч чтения · 250 слов/мин", ReadingTime.inputHint("15000"))
    }

    @Test fun largeVolumesDoNotOverflowMinuteConversion() {
        assertEquals(143_165.57646666668, ReadingTime.hours(Int.MAX_VALUE.toLong()), 0.0001)
    }
}
