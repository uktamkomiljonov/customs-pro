package com.vireon.customs.domain.repository

import com.vireon.customs.core.common.result.Result
import com.vireon.customs.domain.model.HsCommodity
import com.vireon.customs.domain.model.TariffMeasure
import com.vireon.customs.domain.model.TariffSnapshot

interface HsRepository {

    suspend fun searchByText(query: String, limit: Int = 50): Result<List<HsCommodity>>

    suspend fun searchByCode(prefix: String, limit: Int = 50): Result<List<HsCommodity>>

    suspend fun getCommodity(code: String): Result<HsCommodity>

    suspend fun getMeasures(hsCode: String, onDate: String): Result<List<TariffMeasure>>

    suspend fun getSnapshot(hsCode: String, onDate: String): Result<TariffSnapshot>

    suspend fun refreshCache(): Result<Unit>
}