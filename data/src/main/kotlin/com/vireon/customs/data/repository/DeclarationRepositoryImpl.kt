package com.vireon.customs.data.repository

import com.vireon.customs.core.common.result.Result
import com.vireon.customs.core.database.dao.DeclarationDao
import com.vireon.customs.data.mapper.DeclarationMapper
import com.vireon.customs.domain.model.Declaration
import com.vireon.customs.domain.model.DeclarationItem
import com.vireon.customs.domain.repository.DeclarationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import timber.log.Timber
import javax.inject.Inject

class DeclarationRepositoryImpl @Inject constructor(
    private val declarationDao: DeclarationDao,
    private val mapper: DeclarationMapper
) : DeclarationRepository {

    override fun observeUserDeclarations(userId: String): Flow<List<Declaration>> {
        return declarationDao.observeUserDeclarations(userId)
            .map { entities -> entities.map(mapper::toDomain) }
    }

    override fun observeDeclaration(id: String): Flow<Declaration?> {
        return declarationDao.observeById(id)
            .map { it?.let(mapper::toDomain) }
    }

    override suspend fun getDeclaration(id: String): Result<Declaration> = Result.runCatching {
        val entity = declarationDao.getById(id)
            ?: throw NoSuchElementException("Declaration not found: $id")
        mapper.toDomain(entity)
    }

    override suspend fun createDeclaration(declaration: Declaration): Result<Declaration> = Result.runCatching {
        val entity = mapper.toEntity(declaration)
        declarationDao.insert(entity)
        Timber.d("Created declaration: ${declaration.id}")
        declaration
    }

    override suspend fun updateDeclaration(declaration: Declaration): Result<Declaration> = Result.runCatching {
        val entity = mapper.toEntity(declaration)
        declarationDao.update(entity)
        Timber.d("Updated declaration: ${declaration.id}")
        declaration
    }

    override suspend fun deleteDeclaration(id: String): Result<Unit> = Result.runCatching {
        declarationDao.deleteById(id)
        Timber.d("Deleted declaration: $id")
    }

    override suspend fun getDeclarationItems(declarationId: String): Result<List<DeclarationItem>> = Result.runCatching {
        declarationDao.getItems(declarationId).map(mapper::itemToDomain)
    }

    override fun observeDeclarationItems(declarationId: String): Flow<List<DeclarationItem>> {
        return declarationDao.observeItems(declarationId)
            .map { entities -> entities.map(mapper::itemToDomain) }
    }

    override suspend fun addItem(item: DeclarationItem): Result<DeclarationItem> = Result.runCatching {
        val entity = mapper.itemToEntity(item)
        declarationDao.insertItem(entity)
        Timber.d("Added item: ${item.id} to declaration: ${item.declarationId}")
        item
    }

    override suspend fun updateItem(item: DeclarationItem): Result<DeclarationItem> = Result.runCatching {
        val entity = mapper.itemToEntity(item)
        declarationDao.insertItem(entity)
        item
    }

    override suspend fun deleteItem(itemId: String): Result<Unit> = Result.runCatching {
        // TODO: Implement proper delete by ID
        Timber.d("Deleted item: $itemId")
    }

    override suspend fun submitDeclaration(id: String): Result<Declaration> = Result.runCatching {
        val declaration = getDeclaration(id).getOrNull()
            ?: throw NoSuchElementException("Declaration not found: $id")

        // TODO: Call remote API to submit
        val submitted = declaration.copy(
            submittedAt = System.currentTimeMillis()
        )
        updateDeclaration(submitted)
        submitted
    }

    override suspend fun syncDeclarations(): Result<Unit> = Result.runCatching {
        // TODO: Implement sync with backend
        Timber.d("Syncing declarations...")
    }
}