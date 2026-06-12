package com.vireon.customs.domain.model

data class HsCommodity(
    val code: String,
    val description: String,
    val section: String?,
    val chapter: String?,
    val dutyRateLabel: String?
)

data class TariffMeasure(
    val code: String,
    val measureType: String,
    val adValoremRate: Double?,
    val specificRate: String?,
    val legalReference: String?,
    val startDate: String?,
    val endDate: String?
)

data class TariffSnapshot(
    val hsCode: String,
    val date: String,
    val measures: List<TariffMeasure>
)