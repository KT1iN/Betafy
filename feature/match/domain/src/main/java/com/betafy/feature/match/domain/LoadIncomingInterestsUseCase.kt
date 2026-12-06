package com.betafy.feature.match.domain

import com.betafy.feature.match.domain.model.IncomingInterest
import com.betafy.feature.match.domain.model.MatchCatalog
import com.betafy.feature.match.domain.model.StoredMatch
import kotlinx.coroutines.flow.map

class LoadIncomingInterestsUseCase(
    private val repository: MatchRepository
) {
    suspend operator fun invoke(userId: String): Result<List<IncomingInterest>> {
        if (userId.isBlank()) return Result.success(emptyList())
        return repository.loadCatalog().map { interests(it, userId, System.currentTimeMillis()) }
    }

    fun observe(userId: String) = repository.observeMatches().map { invoke(userId).getOrThrow() }

    suspend fun answer(userId: String, id: String, accepted: Boolean): Result<String?> {
        val catalog = repository.loadCatalog().getOrElse { return Result.failure(it) }
        val match = catalog.matches.firstOrNull { it.id == id }
        if (userId.isBlank() || match == null || recipient(catalog, match) != userId || !waiting(match, System.currentTimeMillis())) {
            return Result.failure(IllegalStateException("Этот запрос уже обработан или недоступен"))
        }
        return repository.answerMatch(id, if (accepted) ACCEPTED else DECLINED)
            .map { if (accepted) id else null }
    }

    companion object {
        fun interests(catalog: MatchCatalog, userId: String, now: Long = 0L): List<IncomingInterest> =
            catalog.matches.mapNotNull { match ->
                val recipient = recipient(catalog, match)
                if (recipient.isBlank() || recipient == match.initiatorId) return@mapNotNull null
                when {
                    recipient == userId && waiting(match, now) -> {
                        val person = catalog.people[match.initiatorId]
                        val username = nickname(catalog, match.initiatorId)
                        val name = listOf(person?.firstName.orEmpty(), person?.lastName.orEmpty())
                            .filter { it.isNotBlank() }.joinToString(" ")
                        IncomingInterest(match.id, interestText(name, username))
                    }
                    match.initiatorId == userId && match.status.trim().equals(DECLINED, true) -> {
                        val nick = nickname(catalog, recipient).trim().removePrefix("@")
                        val who = if (nick.isBlank()) "Пользователь" else "Пользователь @$nick"
                        IncomingInterest(match.id, "$who отклонил ваш запрос", declined = true)
                    }
                    else -> null
                }
            }

        private fun waiting(match: StoredMatch, now: Long): Boolean =
            match.status.trim().equals(WAITING, true) &&
                (now == 0L || match.createdAt == 0L || swipeStillHidden(match.createdAt, now))

        private fun recipient(catalog: MatchCatalog, match: StoredMatch): String {
            if (match.recipientId.isNotBlank()) return match.recipientId
            if (match.initiatorId != match.readerId) return match.readerId
            val workId = catalog.requests.firstOrNull { it.id == match.requestId }?.workId ?: return ""
            return catalog.works.firstOrNull { it.id == workId }?.writerId.orEmpty()
        }

        private fun nickname(catalog: MatchCatalog, user: String): String =
            catalog.people[user]?.username?.takeIf { it.isNotBlank() } ?: catalog.names[user].orEmpty()

        private const val WAITING = "ожидает"
        private const val ACCEPTED = "принят"
        private const val DECLINED = "отклонён"
    }
}
