package com.vireon.customs.domain.usecase.declaration

import com.vireon.customs.core.common.result.Result
import com.vireon.customs.domain.model.Declaration
import com.vireon.customs.domain.repository.DeclarationRepository
import javax.inject.Inject

class UpdateDeclarationUseCase @Inject constructor(
    private val declarationRepository: DeclarationRepository
) {
    suspend operator fun invoke(declaration: Declaration): Result<Declaration> {
        val updated = declaration.copy(updatedAt = System.currentTimeMillis())
        return declarationRepository.updateDeclaration(updated)
    }
}