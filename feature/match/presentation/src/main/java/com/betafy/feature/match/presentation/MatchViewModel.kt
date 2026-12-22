package com.betafy.feature.match.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.betafy.feature.match.domain.LoadIncomingInterestsUseCase
import com.betafy.feature.match.domain.LoadMatchBoardUseCase
import com.betafy.feature.match.domain.ProposeMatchUseCase
import com.betafy.feature.match.domain.SwipeLog
import com.betafy.feature.match.domain.model.MatchLine
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MatchUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val notice: String? = null,
    val hasReaderProfile: Boolean = false,
    val hasOpenRequests: Boolean = false,
    val writerLines: List<MatchLine> = emptyList(),
    val readerLines: List<MatchLine> = emptyList(),
    val pendingKey: String? = null
)

@HiltViewModel
class MatchViewModel @Inject constructor(
    private val loadBoard: LoadMatchBoardUseCase,
    private val propose: ProposeMatchUseCase,
    private val incoming: LoadIncomingInterestsUseCase,
    private val swipes: SwipeLog
) : ViewModel() {
    private val _state = MutableStateFlow(MatchUiState())
    val state: StateFlow<MatchUiState> = _state.asStateFlow()
    private var userId: String = ""
    private var loadJob: Job? = null
    private var requestJob: Job? = null
    private var refreshQueued = false
    private val seenDeclines = mutableSetOf<String>()

    fun open(userId: String) {
        if (this.userId != userId) {
            loadJob?.cancel()
            requestJob?.cancel()
            refreshQueued = false
            seenDeclines.clear()
            _state.value = MatchUiState()
        }
        this.userId = userId
        reload()
    }

    fun reload() {
        if (userId.isBlank()) {
            _state.value = MatchUiState(loading = false, error = "Нужно войти в аккаунт")
            return
        }
        if (_state.value.pendingKey != null) {
            refreshQueued = true
            return
        }
        loadJob?.cancel()
        loadJob = viewModelScope.launch { load(notice = null) }
    }

    fun skip(line: MatchLine) {
        val now = System.currentTimeMillis()
        swipes.remember(userId, line.key, now)
        val hidden = swipes.hidden(userId, now)
        _state.update { state ->
            state.copy(
                writerLines = state.writerLines.filter { it.key !in hidden },
                readerLines = state.readerLines.filter { it.key !in hidden }
            )
        }
    }

    fun propose(line: MatchLine) {
        val current = _state.value
        val senderId = userId
        if (senderId.isBlank() || current.loading || current.pendingKey != null) return
        if ((current.writerLines + current.readerLines).none { it.key == line.key }) return
        _state.update { it.copy(pendingKey = line.key, error = null, notice = null) }
        requestJob = viewModelScope.launch {
            propose(senderId, line.requestId, line.readerId).fold(
                onSuccess = {
                    if (userId == senderId) _state.update { state ->
                        state.copy(
                            pendingKey = null,
                            error = null,
                            notice = if (line.writerSide) "Приглашение отправлено" else "Отклик отправлен",
                            writerLines = state.writerLines.filterNot { it.key == line.key },
                            readerLines = state.readerLines.filterNot { it.key == line.key }
                        )
                    }
                },
                onFailure = { error ->
                    if (userId == senderId) _state.update {
                        it.copy(pendingKey = null, error = error.message ?: "Не удалось выполнить запрос")
                    }
                }
            )
            if (userId == senderId && refreshQueued) {
                refreshQueued = false
                reload()
            }
        }
    }

    fun observeNotices(userId: String) = incoming.observe(userId).retryWhen { _, attempt ->
        delay((attempt + 1).coerceAtMost(6) * 5_000)
        true
    }

    fun refreshAfterDeclines(userId: String, ids: List<String>) {
        if (this.userId == userId && userId.isNotBlank() && seenDeclines.addAll(ids)) reload()
    }

    suspend fun answerInterest(userId: String, id: String, accepted: Boolean): Result<String?> =
        incoming.answer(userId, id, accepted).onSuccess {
            if (this.userId == userId) reload()
        }

    private suspend fun load(notice: String?) {
        _state.update { it.copy(loading = true, error = null, notice = notice, pendingKey = null) }
        loadBoard(userId).fold(
            onSuccess = { board ->
                val hidden = swipes.hidden(userId, System.currentTimeMillis())
                _state.value = MatchUiState(
                    loading = false,
                    notice = notice,
                    hasReaderProfile = board.hasReaderProfile,
                    hasOpenRequests = board.hasOpenRequests,
                    writerLines = board.writerLines.filter { it.key !in hidden },
                    readerLines = board.readerLines.filter { it.key !in hidden }
                )
            },
            onFailure = { error ->
                _state.value = MatchUiState(
                    loading = false,
                    error = error.message ?: "Не удалось выполнить запрос"
                )
            }
        )
    }
}
