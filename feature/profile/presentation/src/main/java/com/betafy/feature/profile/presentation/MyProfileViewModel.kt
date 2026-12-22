package com.betafy.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.betafy.feature.profile.domain.model.MyProfile
import com.betafy.feature.profile.domain.BetaReadingDraft
import com.betafy.feature.profile.domain.OpenBetaReadingUseCase
import com.betafy.feature.profile.domain.GetFeedbackTypesUseCase
import com.betafy.feature.profile.domain.repository.MyProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MyProfileUiState(
    val isLoading: Boolean = true,
    val profile: MyProfile? = null,
    val error: String? = null
)

@HiltViewModel
class MyProfileViewModel @Inject constructor(
    private val repository: MyProfileRepository,
    private val openBetaReading: OpenBetaReadingUseCase,
    private val getFeedbackTypes: GetFeedbackTypesUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(MyProfileUiState())
    val state: StateFlow<MyProfileUiState> = _state.asStateFlow()

    suspend fun openBetaReading(workId: String, description: String, cooperationType: String, feedbackIds: Set<String>): Result<String> =
        openBetaReading(BetaReadingDraft(workId, description, cooperationType, feedbackIds))

    suspend fun loadFeedbackTypes() = getFeedbackTypes()

    private var job: Job? = null

    fun refresh() {
        if (job?.isActive == true) return
        job = viewModelScope.launch {
            _state.update { it.copy(isLoading = it.profile == null, error = null) }
            repository.loadMyProfile()
                .onSuccess { profile ->
                    _state.value = MyProfileUiState(isLoading = false, profile = profile)
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(isLoading = false, error = e.message ?: "Не удалось загрузить профиль")
                    }
                }
        }
    }
}