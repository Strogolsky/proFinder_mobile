package cvut.fit.kot.domain.useCase.specialist

import cvut.fit.kot.data.model.ReviewResponse
import cvut.fit.kot.data.repository.SpecialistRepository
import javax.inject.Inject

class GetReviewListUseCase @Inject constructor(
    private val repository: SpecialistRepository
) {

    suspend operator fun invoke(id: Long): Result<List<ReviewResponse>> {
        return repository.getReviewList(id)
    }
}