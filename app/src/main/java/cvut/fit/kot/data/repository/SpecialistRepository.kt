package cvut.fit.kot.data.repository

import cvut.fit.kot.data.model.ReviewRequest
import cvut.fit.kot.data.model.ReviewResponse
import cvut.fit.kot.data.model.SpecialistResponse
import cvut.fit.kot.data.remote.api.SpecialistApi
import retrofit2.HttpException
import javax.inject.Inject

class SpecialistRepository @Inject constructor(
    private val api: SpecialistApi
) {
    suspend fun getById(specialistId: Long): Result<SpecialistResponse> = runCatching {
        val response = api.getById(specialistId)
        if (response.isSuccessful) {
            response.body() ?: throw IllegalStateException("Empty response body")
        } else {
            throw HttpException(response)
        }
    }

    suspend fun getReviewList(specialistId: Long): Result<List<ReviewResponse>> = runCatching {
        val response = api.getReviewList(specialistId)
        if (response.isSuccessful) {
            response.body() ?: throw IllegalStateException("Empty response body")
        } else {
            throw HttpException(response)
        }
    }

    suspend fun createReview(specialistId: Long,
                             request: ReviewRequest): Result<List<ReviewResponse>> = runCatching {
        val response = api.createReview(specialistId, request)
        if (response.isSuccessful) {
            response.body() ?: throw IllegalStateException("Empty response body")
        } else {
            throw HttpException(response)
        }
    }
}