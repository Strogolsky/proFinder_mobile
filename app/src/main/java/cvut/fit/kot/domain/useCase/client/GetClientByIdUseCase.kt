package cvut.fit.kot.domain.useCase.client

import cvut.fit.kot.data.model.ClientResponse
import cvut.fit.kot.data.repository.ClientRepository
import javax.inject.Inject

class GetClientByIdUseCase @Inject constructor(
    private val repository: ClientRepository
    ) {
    suspend operator fun invoke(id: Long): Result<ClientResponse> {
        return repository.getById(id)
    }
}