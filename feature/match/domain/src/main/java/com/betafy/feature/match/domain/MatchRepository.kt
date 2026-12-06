package com.betafy.feature.match.domain

import com.betafy.feature.match.domain.model.MatchCatalog
import com.betafy.feature.match.domain.model.NewMatch
import com.betafy.feature.match.domain.model.StoredMatch
import kotlinx.coroutines.flow.Flow

interface MatchRepository {
    suspend fun loadCatalog(): Result<MatchCatalog>
    suspend fun createMatch(match: NewMatch): Result<Unit>
    fun observeMatches(): Flow<List<StoredMatch>>
    suspend fun answerMatch(id: String, status: String): Result<Unit>
}
