package cvut.fit.kot.domain.useCase.specialist

import cvut.fit.kot.data.model.ReviewDto
import cvut.fit.kot.data.repository.SpecialistRepository
import javax.inject.Inject

class GetReviewListUseCase @Inject constructor(
    private val repository: SpecialistRepository
) {

    suspend operator fun invoke(id: Long): Result<List<ReviewDto>> {
        return repository.getReviewList(id)
    }
}