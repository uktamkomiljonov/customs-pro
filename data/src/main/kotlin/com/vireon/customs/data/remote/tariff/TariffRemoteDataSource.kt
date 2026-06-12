package com.vireon.customs.data.remote.tariff

import com.vireon.customs.data.remote.tariff.dto.HsRemoteDto
import com.vireon.customs.data.remote.tariff.dto.TariffMeasureRemoteDto
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

interface TariffRemoteDataSource {
    suspend fun searchHsText(query: String, limit: Int): List<HsRemoteDto>
    suspend fun searchHsCode(prefix: String, limit: Int): List<HsRemoteDto>
    suspend fun fetchMeasures(hsCode: String, date: String): List<TariffMeasureRemoteDto>
}

@Singleton
class TariffRemoteDataSourceImpl @Inject constructor(
    private val ukTariffApi: UkTariffApi
) : TariffRemoteDataSource {

    override suspend fun searchHsText(query: String, limit: Int): List<HsRemoteDto> {
        Timber.d("Searching HS by text: $query")
        return try {
            // TODO: Implement actual API call
            // val response = ukTariffApi.searchByText(query)
            // response.data.map { /* map to DTO */ }
            emptyList()
        } catch (e: Exception) {
            Timber.e(e, "Failed to search HS by text")
            throw e
        }
    }

    override suspend fun searchHsCode(prefix: String, limit: Int): List<HsRemoteDto> {
        Timber.d("Searching HS by code: $prefix")
        return try {
            // TODO: Implement actual API call
            emptyList()
        } catch (e: Exception) {
            Timber.e(e, "Failed to search HS by code")
            throw e
        }
    }

    override suspend fun fetchMeasures(hsCode: String, date: String): List<TariffMeasureRemoteDto> {
        Timber.d("Fetching measures for $hsCode on $date")
        return try {
            // TODO: Implement actual API call
            // Mock data for now
            listOf(
                TariffMeasureRemoteDto(
                    measureType = "Third country duty",
                    adValoremRate = 0.12,
                    specificRate = null,
                    legalReference = "EU Regulation 123/2024",
                    startDate = "2024-01-01",
                    endDate = null
                )
            )
        } catch (e: Exception) {
            Timber.e(e, "Failed to fetch measures")
            throw e
        }
    }
}