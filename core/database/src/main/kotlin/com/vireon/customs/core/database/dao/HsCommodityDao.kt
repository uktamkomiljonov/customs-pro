package com.vireon.customs.core.database.dao

import androidx.room.*
import com.vireon.customs.core.database.entity.HsCommodityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HsCommodityDao {

    @Query("""
        SELECT * FROM hs_commodities 
        WHERE code LIKE :query || '%' 
        ORDER BY code 
        LIMIT :limit
    """)
    suspend fun searchByCode(query: String, limit: Int = 50): List<HsCommodityEntity>

    @Query("""
        SELECT hs.* FROM hs_commodities hs
        JOIN hs_commodities_fts fts ON hs.code = fts.code
        WHERE hs_commodities_fts MATCH :query
        LIMIT :limit
    """)
    suspend fun searchByText(query: String, limit: Int = 50): List<HsCommodityEntity>

    @Query("SELECT * FROM hs_commodities WHERE code = :code")
    suspend fun getByCode(code: String): HsCommodityEntity?

    @Query("SELECT * FROM hs_commodities WHERE code = :code")
    fun observeByCode(code: String): Flow<HsCommodityEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(commodity: HsCommodityEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(commodities: List<HsCommodityEntity>)

    @Query("DELETE FROM hs_commodities WHERE cached_at < :timestamp")
    suspend fun deleteOlderThan(timestamp: Long)
}