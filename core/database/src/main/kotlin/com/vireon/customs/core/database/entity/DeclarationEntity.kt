package com.vireon.customs.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(
    tableName = "declarations",
    indices = [
        Index(value = ["user_id"]),
        Index(value = ["status"]),
        Index(value = ["created_at"])
    ]
)
data class DeclarationEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "number")
    val number: String?,

    @ColumnInfo(name = "user_id")
    val userId: String,

    @ColumnInfo(name = "company_id")
    val companyId: String?,

    @ColumnInfo(name = "status")
    val status: String, // DRAFT, READY, SUBMITTED, PAID, RELEASED, REJECTED

    @ColumnInfo(name = "direction")
    val direction: String, // ENTRY, EXIT

    @ColumnInfo(name = "purpose")
    val purpose: String?,

    @ColumnInfo(name = "has_luggage")
    val hasLuggage: Boolean,

    @ColumnInfo(name = "vehicle_json")
    val vehicleJson: String?,

    @ColumnInfo(name = "person_json")
    val personJson: String?,

    @ColumnInfo(name = "totals_json")
    val totalsJson: String?,

    @ColumnInfo(name = "created_at")
    val createdAt: Long,

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,

    @ColumnInfo(name = "submitted_at")
    val submittedAt: Long?,

    @ColumnInfo(name = "released_at")
    val releasedAt: Long?,

    @ColumnInfo(name = "synced")
    val synced: Boolean = false
)