package com.vireon.customs.core.database.dao

import androidx.room.*
import com.vireon.customs.core.database.entity.DeclarationEntity
import com.vireon.customs.core.database.entity.DeclarationItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DeclarationDao {

    @Query("SELECT * FROM declarations WHERE user_id = :userId ORDER BY created_at DESC")
    fun observeUserDeclarations(userId: String): Flow<List<DeclarationEntity>>

    @Query("SELECT * FROM declarations WHERE id = :id")
    suspend fun getById(id: String): DeclarationEntity?

    @Query("SELECT * FROM declarations WHERE id = :id")
    fun observeById(id: String): Flow<DeclarationEntity?>

    @Query("SELECT * FROM declarations WHERE status = :status ORDER BY created_at DESC")
    suspend fun getByStatus(status: String): List<DeclarationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(declaration: DeclarationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(declarations: List<DeclarationEntity>)

    @Update
    suspend fun update(declaration: DeclarationEntity)

    @Delete
    suspend fun delete(declaration: DeclarationEntity)

    @Query("DELETE FROM declarations WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM declaration_items WHERE declaration_id = :declarationId")
    suspend fun getItems(declarationId: String): List<DeclarationItemEntity>

    @Query("SELECT * FROM declaration_items WHERE declaration_id = :declarationId")
    fun observeItems(declarationId: String): Flow<List<DeclarationItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: DeclarationItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<DeclarationItemEntity>)

    @Delete
    suspend fun deleteItem(item: DeclarationItemEntity)

    @Transaction
    suspend fun insertDeclarationWithItems(
        declaration: DeclarationEntity,
        items: List<DeclarationItemEntity>
    ) {
        insert(declaration)
        insertItems(items)
    }
}