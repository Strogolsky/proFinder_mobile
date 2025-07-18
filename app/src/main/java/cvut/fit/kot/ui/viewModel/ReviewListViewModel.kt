package cvut.fit.kot.ui.viewModel

import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cvut.fit.kot.data.model.ReviewDto
import cvut.fit.kot.domain.useCase.GetAvatarUseCase
import cvut.fit.kot.domain.useCase.specialist.GetReviewListUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReviewUiModel(
    val avatar: ImageBitmap?,
    val author: String,
    val rating: Int,
    val comment: String
)

@HiltViewModel
class ReviewListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getReviews: GetReviewListUseCase
) : ViewModel() {

    data class ReviewUiModel(
        val id: Long,
        val rating: Int,
        val comment: String
    )

    sealed interface UiState {
        object Loading : UiState
        data class Success(val data: List<ReviewUiModel>) : UiState
        data class Error(val throwable: Throwable) : UiState
    }

    private val _state = MutableStateFlow<UiState>(UiState.Loading)
    val state: StateFlow<UiState> = _state

    private val specialistId = checkNotNull(savedStateHandle["id"]) as Long

    init { load() }

    private fun load() = viewModelScope.launch {
        _state.value = UiState.Loading
        try {
            val list = getReviews(specialistId).getOrThrow()
                .map { it.toUi() }

            _state.value = UiState.Success(list)
        } catch (t: Throwable) {
            _state.value = UiState.Error(t)
        }
    }

    private fun ReviewDto.toUi() = ReviewUiModel(
        id      = id,
        rating  = rating,
        comment = comment
    )
}
