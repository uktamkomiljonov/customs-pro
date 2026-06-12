package com.vireon.customs.data.repository

import com.vireon.customs.core.common.result.Result
import com.vireon.customs.core.database.dao.HsCommodityDao
import com.vireon.customs.data.mapper.HsMapper
import com.vireon.customs.data.remote.tariff.TariffRemoteDataSource
import com.vireon.customs.domain.model.HsCommodity
import com.vireon.customs.domain.model.TariffMeasure
import com.vireon.customs.domain.model.TariffSnapshot
import com.vireon.customs.domain.repository.HsRepository
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HsRepositoryImpl @Inject constructor(
    private val remoteDataSource: TariffRemoteDataSource,
    private val localDao: HsCommodityDao,
    private val mapper: HsMapper
) : HsRepository {

    override suspend fun searchByText(query: String, limit: Int): Result<List<HsCommodity>> = Result.runCatching {
        // Сначала ищем локально
        val localResults = localDao.searchByText(query, limit)

        if (localResults.isNotEmpty()) {
            Timber.d("Found ${localResults.size} results in local cache")
            return@runCatching localResults.map(mapper::toDomain)
        }

        // Если не нашли локально - запрашиваем удалённо
        Timber.d("Fetching from remote: $query")
        val remoteResults = remoteDataSource.searchHsText(query, limit)

        // Сохраняем в кэш
        val entities = remoteResults.map(mapper::toEntity)
        localDao.insertAll(entities)

        remoteResults.map(mapper::remoteToDomain)
    }

    override suspend fun searchByCode(prefix: String, limit: Int): Result<List<HsCommodity>> = Result.runCatching {
        val localResults = localDao.searchByCode(prefix, limit)

        if (localResults.isNotEmpty()) {
            return@runCatching localResults.map(mapper::toDomain)
        }

        val remoteResults = remoteDataSource.searchHsCode(prefix, limit)
        val entities = remoteResults.map(mapper::toEntity)
        localDao.insertAll(entities)

        remoteResults.map(mapper::remoteToDomain)
    }

    override suspend fun getCommodity(code: String): Result<HsCommodity> = Result.runCatching {
        val local = localDao.getByCode(code)

        if (local != null) {
            return@runCatching mapper.toDomain(local)
        }

        // Fetch from remote and cache
        val remote = remoteDataSource.searchHsCode(code, 1).firstOrNull()
            ?: throw NoSuchElementException("HS code not found: $code")

        localDao.insert(mapper.toEntity(remote))
        mapper.remoteToDomain(remote)
    }

    override suspend fun getMeasures(hsCode: String, onDate: String): Result<List<TariffMeasure>> = Result.runCatching {
        val measures = remoteDataSource.fetchMeasures(hsCode, onDate)
        measures.map(mapper::measureToDomain)
    }

    override suspend fun getSnapshot(hsCode: String, onDate: String): Result<TariffSnapshot> = Result.runCatching {
        val measures = remoteDataSource.fetchMeasures(hsCode, onDate)
        TariffSnapshot(
            hsCode = hsCode,
            date = onDate,
            measures = measures.map(mapper::measureToDomain)
        )
    }

    override suspend fun refreshCache(): Result<Unit> = Result.runCatching {
        // Удаляем старые записи (старше 7 дней)
        val weekAgo = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000)
        localDao.deleteOlderThan(weekAgo)
        Timber.d("Cache cleaned: removed entries older than 7 days")
    }
}