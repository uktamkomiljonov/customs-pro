package com.vireon.customs.data.mapper

import com.google.gson.Gson
import com.vireon.customs.core.database.entity.DeclarationEntity
import com.vireon.customs.core.database.entity.DeclarationItemEntity
import com.vireon.customs.domain.model.*
import javax.inject.Inject

class DeclarationMapper @Inject constructor(
    private val gson: Gson
) {

    fun toDomain(entity: DeclarationEntity): Declaration {
        return Declaration(
            id = entity.id,
            number = entity.number,
            userId = entity.userId,
            companyId = entity.companyId,
            status = DeclarationStatus.valueOf(entity.status),
            direction = Direction.valueOf(entity.direction),
            purpose = entity.purpose?.let { TripPurpose.valueOf(it) },
            hasLuggage = entity.hasLuggage,
            vehicle = entity.vehicleJson?.let { gson.fromJson(it, Vehicle::class.java) },
            person = entity.personJson?.let { gson.fromJson(it, PersonInfo::class.java) },
            totals = entity.totalsJson?.let { gson.fromJson(it, CalculationTotals::class.java) },
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt,
            submittedAt = entity.submittedAt,
            releasedAt = entity.releasedAt
        )
    }

    fun toEntity(domain: Declaration): DeclarationEntity {
        return DeclarationEntity(
            id = domain.id,
            number = domain.number,
            userId = domain.userId,
            companyId = domain.companyId,
            status = domain.status.name,
            direction = domain.direction.name,
            purpose = domain.purpose?.name,
            hasLuggage = domain.hasLuggage,
            vehicleJson = domain.vehicle?.let { gson.toJson(it) },
            personJson = domain.person?.let { gson.toJson(it) },
            totalsJson = domain.totals?.let { gson.toJson(it) },
            createdAt = domain.createdAt,
            updatedAt = domain.updatedAt,
            submittedAt = domain.submittedAt,
            releasedAt = domain.releasedAt,
            synced = false
        )
    }

    fun itemToDomain(entity: DeclarationItemEntity): DeclarationItem {
        return DeclarationItem(
            id = entity.id,
            declarationId = entity.declarationId,
            name = entity.name,
            hsCode = entity.hsCode,
            quantity = entity.quantity,
            unit = entity.unit,
            valueUsd = entity.valueUsd,
            grossWeightKg = entity.grossWeightKg,
            netWeightKg = entity.netWeightKg,
            dutyRate = entity.dutyRate,
            vatRate = entity.vatRate,
            exciseRate = entity.exciseRate,
            dutyAmount = entity.dutyAmount,
            vatAmount = entity.vatAmount,
            exciseAmount = entity.exciseAmount
        )
    }

    fun itemToEntity(domain: DeclarationItem): DeclarationItemEntity {
        return DeclarationItemEntity(
            id = domain.id,
            declarationId = domain.declarationId,
            name = domain.name,
            hsCode = domain.hsCode,
            quantity = domain.quantity,
            unit = domain.unit,
            valueUsd = domain.valueUsd,
            grossWeightKg = domain.grossWeightKg,
            netWeightKg = domain.netWeightKg,
            dutyRate = domain.dutyRate,
            vatRate = domain.vatRate,
            exciseRate = domain.exciseRate,
            dutyAmount = domain.dutyAmount,
            vatAmount = domain.vatAmount,
            exciseAmount = domain.exciseAmount,
            createdAt = System.currentTimeMillis()
        )
    }
}