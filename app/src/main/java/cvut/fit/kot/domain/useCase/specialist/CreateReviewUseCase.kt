package cvut.fit.kot.domain.useCase.specialist

import cvut.fit.kot.data.model.ReviewRequest
import cvut.fit.kot.data.model.ReviewResponse
import cvut.fit.kot.data.repository.SpecialistRepository
import javax.inject.Inject

class CreateReviewUseCase @Inject constructor(
    private val repository: SpecialistRepository
) {

    suspend operator fun invoke(id: Long, request: ReviewRequest): Result<List<ReviewResponse>> {
        return repository.createReview(id, request)
    }
}