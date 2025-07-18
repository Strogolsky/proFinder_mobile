package cvut.fit.kot.data.model

data class ReviewResponse(
    val id: Long,

    val orderId: Long,

    val clientId: Long,

    val specialistId: Long,

    val comment: String,

    val rating: Int
)
