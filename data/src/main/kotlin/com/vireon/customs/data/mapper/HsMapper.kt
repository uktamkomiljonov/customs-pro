package com.vireon.customs.data.mapper

import com.vireon.customs.core.database.entity.HsCommodityEntity
import com.vireon.customs.data.remote.tariff.dto.HsRemoteDto
import com.vireon.customs.data.remote.tariff.dto.TariffMeasureRemoteDto
import com.vireon.customs.domain.model.HsCommodity
import com.vireon.customs.domain.model.TariffMeasure
import javax.inject.Inject

class HsMapper @Inject constructor() {

    fun toDomain(entity: HsCommodityEntity): HsCommodity {
        return HsCommodity(
            code = entity.code,
            description = entity.description,
            section = entity.section,
            chapter = entity.chapter,
            dutyRateLabel = entity.dutyRateLabel
        )
    }

    fun toEntity(dto: HsRemoteDto): HsCommodityEntity {
        return HsCommodityEntity(
            code = dto.code,
            description = dto.description,
            section = dto.section,
            chapter = dto.chapter,
            dutyRateLabel = null, // TODO: Extract from measures
            cachedAt = System.currentTimeMillis()
        )
    }

    fun remoteToDomain(dto: HsRemoteDto): HsCommodity {
        return HsCommodity(
            code = dto.code,
            description = dto.description,
            section = dto.section,
            chapter = dto.chapter,
            dutyRateLabel = null
        )
    }

    fun measureToDomain(dto: TariffMeasureRemoteDto): TariffMeasure {
        return TariffMeasure(
            code = "", // TODO: Get from parent context
            measureType = dto.measureType,
            adValoremRate = dto.adValoremRate,
            specificRate = dto.specificRate,
            legalReference = dto.legalReference,
            startDate = dto.startDate,
            endDate = dto.endDate
        )
    }
}