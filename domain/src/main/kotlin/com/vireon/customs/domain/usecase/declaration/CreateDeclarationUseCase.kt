package com.vireon.customs.domain.usecase.declaration

import com.vireon.customs.core.common.result.Result
import com.vireon.customs.domain.model.Declaration
import com.vireon.customs.domain.model.DeclarationStatus
import com.vireon.customs.domain.model.Direction
import com.vireon.customs.domain.repository.DeclarationRepository
import java.util.UUID
import javax.inject.Inject

class CreateDeclarationUseCase @Inject constructor(
    private val declarationRepository: DeclarationRepository
) {
    suspend operator fun invoke(
        userId: String,
        direction: Direction,
        hasLuggage: Boolean
    ): Result<Declaration> {
        val declaration = Declaration(
            id = UUID.randomUUID().toString(),
            number = null,
            userId = userId,
            companyId = null,
            status = DeclarationStatus.DRAFT,
            direction = direction,
            purpose = null,
            hasLuggage = hasLuggage,
            vehicle = null,
            person = null,
            totals = null,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            submittedAt = null,
            releasedAt = null
        )

        return declarationRepository.createDeclaration(declaration)
    }
}