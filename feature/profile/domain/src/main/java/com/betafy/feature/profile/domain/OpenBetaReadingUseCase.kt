package com.betafy.feature.profile.domain

import com.betafy.feature.profile.domain.model.ProfileChoices
import com.betafy.feature.profile.domain.repository.WorksRepository

data class BetaReadingDraft(
    val workId: String,
    val description: String,
    val cooperationType: String,
    val feedbackTypeIds: Set<String> = emptySet()
) {
    fun problem(): String? = when {
        workId.isBlank() || workId.any { it in ".#$[]/" } -> "Выберите книгу"
        cooperationType !in ProfileChoices.cooperationTypes -> "Выберите формат сотрудничества"
        description.trim().length > 1000 -> "Описание должно быть не длиннее 1000 знаков"
        feedbackTypeIds.any { id -> id.isBlank() || id.any { it in ".#$[]/" } } -> "Проверьте выбранную обратную связь"
        else -> null
    }
}

class OpenBetaReadingUseCase(private val repository: WorksRepository) {
    suspend operator fun invoke(draft: BetaReadingDraft): Result<String> {
        draft.problem()?.let { return Result.failure(IllegalArgumentException(it)) }
        return repository.openBetaReading(draft.copy(description = draft.description.trim()))
    }
}
