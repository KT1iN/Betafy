package com.betafy.feature.match.presentation

import com.betafy.feature.match.domain.*
import com.betafy.feature.match.domain.model.*
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MatchViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test fun successRemovesOnlySentPairWithoutReloadingBoard() = runTest {
        val repository = FakeMatches()
        val model = model(repository)
        model.open("writer")
        advanceUntilIdle()
        val line = model.state.value.writerLines.first()
        repository.response = CompletableDeferred()
        model.propose(line)
        model.propose(line)
        runCurrent()
        assertEquals(line.key, model.state.value.pendingKey)
        assertEquals(2, model.state.value.writerLines.size)
        assertEquals(1, repository.writes)
        repository.response!!.complete(Result.success(Unit))
        advanceUntilIdle()
        assertNull(model.state.value.pendingKey)
        assertEquals(1, model.state.value.writerLines.size)
        assertFalse(model.state.value.writerLines.any { it.key == line.key })
        assertEquals(2, repository.loads)
        assertFalse(model.state.value.loading)
    }

    @Test fun failureKeepsCardAndAllowsRetry() = runTest {
        val repository = FakeMatches()
        val model = model(repository)
        model.open("writer")
        advanceUntilIdle()
        val line = model.state.value.writerLines.first()
        repository.response = CompletableDeferred(Result.failure(IllegalStateException("Нет связи")))
        model.propose(line)
        advanceUntilIdle()
        assertEquals(line.key, model.state.value.writerLines.first().key)
        assertEquals("Нет связи", model.state.value.error)
        assertNull(model.state.value.pendingKey)
        repository.response = null
        model.propose(line)
        advanceUntilIdle()
        assertFalse(model.state.value.writerLines.any { it.key == line.key })
        assertNull(model.state.value.error)
    }

    @Test fun twentyResponsesNeedOneValidationLoadEachInsteadOfTwoCatalogLoads() = runTest {
        val repository = FakeMatches(readerCount = 21)
        val model = model(repository)
        model.open("writer")
        advanceUntilIdle()
        repeat(20) {
            model.propose(model.state.value.writerLines.first())
            advanceUntilIdle()
            assertFalse(model.state.value.loading)
        }
        assertEquals(20, repository.writes)
        assertEquals(21, repository.loads)
        assertEquals(1, model.state.value.writerLines.size)
    }

    @Test fun switchingAccountCancelsPendingResponseAndDoesNotRestorePreviousBoard() = runTest {
        val repository = FakeMatches()
        val model = model(repository)
        model.open("writer")
        advanceUntilIdle()
        repository.response = CompletableDeferred()
        model.propose(model.state.value.writerLines.first())
        runCurrent()
        model.open("reader0")
        advanceUntilIdle()
        repository.response!!.complete(Result.success(Unit))
        advanceUntilIdle()
        assertTrue(model.state.value.writerLines.isEmpty())
        assertEquals(1, model.state.value.readerLines.size)
        assertNull(model.state.value.pendingKey)
        assertNull(model.state.value.notice)
    }

    @Test fun declineRefreshDuringPendingResponseRunsAfterTheResponseCompletes() = runTest {
        val repository = FakeMatches()
        val model = model(repository)
        model.open("writer")
        advanceUntilIdle()
        repository.response = CompletableDeferred()
        model.propose(model.state.value.writerLines.first())
        runCurrent()
        assertEquals(2, repository.loads)
        model.refreshAfterDeclines("writer", listOf("declined-match"))
        runCurrent()
        assertEquals(2, repository.loads)
        repository.response!!.complete(Result.success(Unit))
        advanceUntilIdle()
        assertEquals(3, repository.loads)
        model.refreshAfterDeclines("writer", listOf("declined-match"))
        advanceUntilIdle()
        assertEquals(3, repository.loads)
    }

    private fun model(repository: MatchRepository) = MatchViewModel(
        LoadMatchBoardUseCase(repository), ProposeMatchUseCase(repository),
        LoadIncomingInterestsUseCase(repository), object : SwipeLog {
            override fun remember(userId: String, key: String, atMillis: Long) = Unit
            override fun hidden(userId: String, nowMillis: Long) = emptySet<String>()
        }
    )

    private class FakeMatches(readerCount: Int = 2) : MatchRepository {
        var loads = 0
        var writes = 0
        var response: CompletableDeferred<Result<Unit>>? = null
        private val catalog = MatchCatalog(
            readers = List(readerCount) { index ->
                ReaderCard("reader$index", "1–3 года", "Русский", 100_000, true, "бесплатно", listOf("fantasy"), listOf("plot"))
            },
            works = listOf(WorkCard("book", "writer", "Книга", 40_000, "Русский", listOf("fantasy"))),
            requests = listOf(RequestCard("request", "book", "бесплатно", "Открыт", "", listOf("plot"))),
            matches = emptyList(), names = mapOf("writer" to "Автор"), genreNames = emptyMap(), feedbackNames = emptyMap()
        )
        override suspend fun loadCatalog(): Result<MatchCatalog> { loads++; return Result.success(catalog) }
        override suspend fun createMatch(match: NewMatch): Result<Unit> { writes++; return response?.await() ?: Result.success(Unit) }
        override fun observeMatches() = emptyFlow<List<StoredMatch>>()
        override suspend fun answerMatch(id: String, status: String) = Result.success(Unit)
    }
}
