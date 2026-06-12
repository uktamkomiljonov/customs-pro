package com.vireon.customs.domain.usecase.hs

import com.vireon.customs.core.common.result.Result
import com.vireon.customs.domain.model.HsCommodity
import com.vireon.customs.domain.repository.HsRepository
import javax.inject.Inject

class SearchHsCommoditiesUseCase @Inject constructor(
    private val hsRepository: HsRepository
) {
    suspend operator fun invoke(query: String): Result<List<HsCommodity>> {
        if (query.isBlank()) {
            return Result.Success(emptyList())
        }

        // Если запрос начинается с цифр - поиск по коду, иначе - текстовый
        return if (query.first().isDigit()) {
            hsRepository.searchByCode(query)
        } else {
            hsRepository.searchByText(query)
        }
    }
}