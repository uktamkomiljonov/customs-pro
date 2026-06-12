package com.vireon.customs.domain.model

data class FxRate(
    val date: String,
    val currency: String,
    val rateToUzs: Double,
    val source: String
)