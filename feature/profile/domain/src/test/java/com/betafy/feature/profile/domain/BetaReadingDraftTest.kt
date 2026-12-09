package com.betafy.feature.profile.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BetaReadingDraftTest {
    @Test
    fun validCooperationAndOptionalDescription() {
        assertNull(BetaReadingDraft("book-id", "", "бесплатно").problem())
        assertNull(BetaReadingDraft("book-id", "Проверить сюжет", "бартер").problem())
        assertNull(BetaReadingDraft("book-id", "", "платно").problem())
    }

    @Test
    fun rejectsInvalidWorkAndCooperationAndOversizedDescription() {
        assertEquals("Выберите книгу", BetaReadingDraft("", "", "бесплатно").problem())
        assertEquals("Выберите книгу", BetaReadingDraft("other/path", "", "бесплатно").problem())
        assertEquals("Выберите формат сотрудничества", BetaReadingDraft("book", "", "").problem())
        assertEquals("Описание должно быть не длиннее 1000 знаков", BetaReadingDraft("book", "a".repeat(1001), "бесплатно").problem())
    }
}
