package com.vireon.customs.data.remote.tariff

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface UkTariffApi {

    @GET("uk/api/sections")
    suspend fun getSections(): UkTariffResponse

    @GET("api/v2/commodities/{code}.json")
    suspend fun getCommodity(
        @Path("code") code: String
    ): CommodityResponse

    @GET("api/v2/commodities/search")
    suspend fun searchCommodities(
        @Query("q") query: String,
        @Query("limit") limit: Int = 50
    ): SearchResponse
}

data class UkTariffResponse(
    val data: List<SectionData>
)

data class SectionData(
    val id: String,
    val title: String
)

data class CommodityResponse(
    val data: CommodityData
)

data class CommodityData(
    val id: String,
    val description: String,
    val measures: List<MeasureData>
)

data class MeasureData(
    val type: String,
    val duty: String?
)

data class SearchResponse(
    val results: List<CommodityData>
)