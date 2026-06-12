package com.vireon.customs.domain.repository

import com.vireon.customs.core.common.result.Result
import com.vireon.customs.domain.model.Declaration
import com.vireon.customs.domain.model.DeclarationItem
import kotlinx.coroutines.flow.Flow

interface DeclarationRepository {

    fun observeUserDeclarations(userId: String): Flow<List<Declaration>>

    fun observeDeclaration(id: String): Flow<Declaration?>

    suspend fun getDeclaration(id: String): Result<Declaration>

    suspend fun createDeclaration(declaration: Declaration): Result<Declaration>

    suspend fun updateDeclaration(declaration: Declaration): Result<Declaration>

    suspend fun deleteDeclaration(id: String): Result<Unit>

    suspend fun getDeclarationItems(declarationId: String): Result<List<DeclarationItem>>

    fun observeDeclarationItems(declarationId: String): Flow<List<DeclarationItem>>

    suspend fun addItem(item: DeclarationItem): Result<DeclarationItem>

    suspend fun updateItem(item: DeclarationItem): Result<DeclarationItem>

    suspend fun deleteItem(itemId: String): Result<Unit>

    suspend fun submitDeclaration(id: String): Result<Declaration>

    suspend fun syncDeclarations(): Result<Unit>
}