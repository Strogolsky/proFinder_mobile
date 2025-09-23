package cvut.fit.kot.ui.viewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cvut.fit.kot.data.model.ReviewResponse
import cvut.fit.kot.domain.useCase.client.GetClientByIdUseCase
import cvut.fit.kot.domain.useCase.specialist.GetReviewListUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReviewUiModel(
    val id: Long,
    val rating: Int,
    val comment: String,
    val authorName: String,
)

@HiltViewModel
class ReviewListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getReviews: GetReviewListUseCase,
    private val getClientById: GetClientByIdUseCase
) : ViewModel() {

    sealed interface UiState {
        object Loading : UiState
        data class Success(val data: List<ReviewUiModel>) : UiState
        data class Error(val throwable: Throwable) : UiState
    }

    private val _state = MutableStateFlow<UiState>(UiState.Loading)
    val state: StateFlow<UiState> = _state

    val specialistId = checkNotNull(savedStateHandle["id"]) as Long

    private val authorCache = mutableMapOf<Long, String>();

    init { load() }

    private fun load() = viewModelScope.launch {
        _state.value = UiState.Loading
        try {
            val reviews = getReviews(specialistId).getOrThrow()

            val ui = reviews.map { review ->
                async {
                    review.toUi(
                        fetchAuthor(review.clientId)
                    )
                }
            }.awaitAll()

            _state.value = UiState.Success(ui)
        } catch (t: Throwable) {
            _state.value = UiState.Error(t)
        }
    }

    private suspend fun fetchAuthor(clientId: Long): String {
        authorCache[clientId]?.let { return it }

        val result = try {
            getClientById(clientId).getOrNull()
        } catch (_: Throwable) {
            null
        }

        val name = result?.firstName?.takeIf { it.isNotBlank() } ?: "Noname"

        authorCache[clientId] = name
        return name
    }

    private fun ReviewResponse.toUi(authorName: String): ReviewUiModel {
        return ReviewUiModel(
            id = id,
            rating = rating,
            comment = comment,
            authorName = authorName,
        )
    }
}
