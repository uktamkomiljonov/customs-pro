package com.vireon.customs.domain.usecase.calculator

import com.vireon.customs.core.common.result.Result
import com.vireon.customs.domain.model.FxRate
import com.vireon.customs.domain.model.CalculationTotals
import com.vireon.customs.domain.repository.FxRepository
import com.vireon.customs.domain.repository.HsRepository
import javax.inject.Inject
import kotlin.math.roundToInt
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class CalculateDutyUseCase @Inject constructor(
    private val hsRepository: HsRepository,
    private val fxRepository: FxRepository
) {
    suspend operator fun invoke(
        hsCode: String,
        valueUsd: Double,
        currency: String,
        date: String
    ): Result<CalculationBreakdown> {

        // Получаем тарифные меры
        val measuresResult = hsRepository.getMeasures(hsCode, date)
        if (measuresResult is Result.Error) {
            return Result.Error(measuresResult.exception)
        }
        val measures = (measuresResult as Result.Success).data

        // Получаем курс валюты
        val fxResult = fxRepository.getRate(currency, date)
        if (fxResult is Result.Error) {
            return Result.Error(fxResult.exception)
        }
        val fxRate = (fxResult as Result.Success).data

        // Конвертируем в UZS
        val valueUzs = valueUsd * fxRate.rateToUzs

        // Находим основные ставки (упрощённо)
        val dutyMeasure = measures.firstOrNull { it.measureType.contains("duty", ignoreCase = true) }
        val dutyRate = dutyMeasure?.adValoremRate ?: 0.0

        val vatRate = 0.12 // 12% НДС (пример)
        val exciseRate = 0.0 // Акциз зависит от товара

        // Расчёты
        val dutyAmount = valueUzs * dutyRate
        val customsValue = valueUzs + dutyAmount
        val vatAmount = customsValue * vatRate
        val exciseAmount = customsValue * exciseRate

        val grandTotal = dutyAmount + vatAmount + exciseAmount

        return Result.Success(
            CalculationBreakdown(
                hsCode = hsCode,
                valueUsd = valueUsd,
                valueUzs = valueUzs,
                exchangeRate = fxRate.rateToUzs,
                dutyRate = dutyRate,
                dutyAmount = dutyAmount.roundToInt().toDouble(),
                vatRate = vatRate,
                vatAmount = vatAmount.roundToInt().toDouble(),
                exciseRate = exciseRate,
                exciseAmount = exciseAmount.roundToInt().toDouble(),
                grandTotal = grandTotal.roundToInt().toDouble()
            )
        )
    }
}

data class CalculationBreakdown(
    val hsCode: String,
    val valueUsd: Double,
    val valueUzs: Double,
    val exchangeRate: Double,
    val dutyRate: Double,
    val dutyAmount: Double,
    val vatRate: Double,
    val vatAmount: Double,
    val exciseRate: Double,
    val exciseAmount: Double,
    val grandTotal: Double
)