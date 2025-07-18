package cvut.fit.kot.ui.viewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cvut.fit.kot.data.model.ReviewRequest
import cvut.fit.kot.domain.useCase.specialist.CreateReviewUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateReviewViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val createReview: CreateReviewUseCase
) : ViewModel() {

    private val specialistId: Long =
        savedStateHandle.get<Long>("id")
            ?: error("id argument missing")

    data class UiState(
        val saving: Boolean = false,
        val error: String? = null,
        val rating: Int = 1,
        val comment: String = ""
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun setRating(v: Int)   = _state.update { it.copy(rating = v) }
    fun setComment(v: String) = _state.update { it.copy(comment = v) }

    fun save(onOk: () -> Unit) = viewModelScope.launch {
        val cur = _state.value
        if (cur.comment.isBlank()) {
            _state.update { it.copy(error = "Comment can’t be empty") }
            return@launch
        }

        _state.update { it.copy(saving = true, error = null) }

        val body = ReviewRequest(
            comment = cur.comment.trim(),
            rating = cur.rating
        )

        createReview(specialistId, body)
            .onSuccess {
                _state.update { it.copy(saving = false) }
                onOk()
            }
            .onFailure { t ->
                _state.update { it.copy(saving = false, error = t.message ?: "Unknown error") }
            }
    }
}

