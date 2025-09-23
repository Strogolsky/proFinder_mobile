package cvut.fit.kot.data.remote.api

import cvut.fit.kot.data.model.ReviewRequest
import cvut.fit.kot.data.model.ReviewResponse
import cvut.fit.kot.data.model.SpecialistResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

interface SpecialistApi {
    @GET("specialist/{specialistId}")
    suspend fun getById(@Path("specialistId") specialistId: Long): Response<SpecialistResponse>

    @GET("specialist/{specialistId}/review")
    suspend fun getReviewList(@Path("specialistId") specialistId: Long): Response<List<ReviewResponse>>

    @PUT("specialist/{specialistId}/review")
    suspend fun createReview(@Path("specialistId") specialistId: Long,
                             @Body request: ReviewRequest): Response<List<ReviewResponse>>
}