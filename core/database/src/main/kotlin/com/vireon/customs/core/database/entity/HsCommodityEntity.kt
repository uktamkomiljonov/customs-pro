package com.vireon.customs.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.PrimaryKey

@Entity(tableName = "hs_commodities")
data class HsCommodityEntity(
    @PrimaryKey
    @ColumnInfo(name = "code")
    val code: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "section")
    val section: String?,

    @ColumnInfo(name = "chapter")
    val chapter: String?,

    @ColumnInfo(name = "duty_rate_label")
    val dutyRateLabel: String?,

    @ColumnInfo(name = "cached_at")
    val cachedAt: Long
)

// FTS таблица для полнотекстового поиска
@Fts4(contentEntity = HsCommodityEntity::class)
@Entity(tableName = "hs_commodities_fts")
data class HsCommodityFts(
    @ColumnInfo(name = "code")
    val code: String,

    @ColumnInfo(name = "description")
    val description: String
)