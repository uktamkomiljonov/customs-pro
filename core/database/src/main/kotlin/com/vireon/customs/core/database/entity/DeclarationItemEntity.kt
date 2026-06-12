package com.vireon.customs.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "declaration_items",
    foreignKeys = [
        ForeignKey(
            entity = DeclarationEntity::class,
            parentColumns = ["id"],
            childColumns = ["declaration_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["declaration_id"])]
)
data class DeclarationItemEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "declaration_id")
    val declarationId: String,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "hs_code")
    val hsCode: String?,

    @ColumnInfo(name = "quantity")
    val quantity: Double,

    @ColumnInfo(name = "unit")
    val unit: String,

    @ColumnInfo(name = "value_usd")
    val valueUsd: Double,

    @ColumnInfo(name = "gross_weight_kg")
    val grossWeightKg: Double?,

    @ColumnInfo(name = "net_weight_kg")
    val netWeightKg: Double?,

    @ColumnInfo(name = "duty_rate")
    val dutyRate: Double?,

    @ColumnInfo(name = "vat_rate")
    val vatRate: Double?,

    @ColumnInfo(name = "excise_rate")
    val exciseRate: Double?,

    @ColumnInfo(name = "duty_amount")
    val dutyAmount: Double?,

    @ColumnInfo(name = "vat_amount")
    val vatAmount: Double?,

    @ColumnInfo(name = "excise_amount")
    val exciseAmount: Double?,

    @ColumnInfo(name = "created_at")
    val createdAt: Long
)