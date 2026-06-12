package com.vireon.customs.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "fx_rates",
    primaryKeys = ["date", "currency"],
    indices = [Index(value = ["date"])]
)
data class FxRateEntity(
    @ColumnInfo(name = "date")
    val date: String, // YYYY-MM-DD

    @ColumnInfo(name = "currency")
    val currency: String, // USD, EUR, GBP, etc.

    @ColumnInfo(name = "rate_to_uzs")
    val rateToUzs: Double,

    @ColumnInfo(name = "source")
    val source: String, // "CBU_UZ", "UK_TARIFF", etc.

    @ColumnInfo(name = "cached_at")
    val cachedAt: Long
)