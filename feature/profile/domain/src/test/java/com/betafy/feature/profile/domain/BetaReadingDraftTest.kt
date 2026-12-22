package com.betafy.feature.profile.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlinx.coroutines.runBlocking
import com.betafy.feature.profile.domain.model.NewWork
import com.betafy.feature.profile.domain.repository.WorksRepository

class BetaReadingDraftTest {
    @Test
    fun validCooperationAndOptionalDescription() {
        assertNull(BetaReadingDraft("book-id", "", "бесплатно").problem())
        assertNull(BetaReadingDraft("book-id", "Проверить сюжет", "бартер").problem())
        assertNull(BetaReadingDraft("book-id", "", "платно").problem())
    }

    @Test
    fun selectedFeedbackIsForwardedAlongWithTrimmedDescription() = runBlocking {
        var captured: BetaReadingDraft? = null
        val useCase = OpenBetaReadingUseCase(object : WorksRepository {
            override suspend fun addWork(work: NewWork): Result<String> = error("Unexpected call")
            override suspend fun openBetaReading(draft: BetaReadingDraft): Result<String> {
                captured = draft
                return Result.success("request")
            }
        })
        assertEquals("request", useCase(BetaReadingDraft("book", "  Сюжет  ", "бесплатно", setOf("plot"))).getOrThrow())
        assertEquals("Сюжет", captured?.description)
        assertEquals(setOf("plot"), captured?.feedbackTypeIds)
    }

    @Test
    fun rejectsInvalidWorkAndCooperationAndOversizedDescription() {
        assertEquals("Выберите книгу", BetaReadingDraft("", "", "бесплатно").problem())
        assertEquals("Выберите книгу", BetaReadingDraft("other/path", "", "бесплатно").problem())
        assertEquals("Выберите формат сотрудничества", BetaReadingDraft("book", "", "").problem())
        assertEquals("Описание должно быть не длиннее 1000 знаков", BetaReadingDraft("book", "a".repeat(1001), "бесплатно").problem())
        assertEquals("Проверьте выбранную обратную связь", BetaReadingDraft("book", "", "бесплатно", setOf("bad/id")).problem())
    }
}
