package com.vireon.customs.domain.repository

import com.vireon.customs.core.common.result.Result
import com.vireon.customs.domain.model.FxRate

interface FxRepository {

    suspend fun getRate(currency: String, onDate: String): Result<FxRate>

    suspend fun getLatestRate(currency: String): Result<FxRate>

    suspend fun refreshRates(date: String): Result<Unit>
}