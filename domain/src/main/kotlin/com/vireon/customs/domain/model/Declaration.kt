package com.vireon.customs.domain.model

data class Declaration(
    val id: String,
    val number: String?,
    val userId: String,
    val companyId: String?,
    val status: DeclarationStatus,
    val direction: Direction,
    val purpose: TripPurpose?,
    val hasLuggage: Boolean,
    val vehicle: Vehicle?,
    val person: PersonInfo?,
    val totals: CalculationTotals?,
    val createdAt: Long,
    val updatedAt: Long,
    val submittedAt: Long?,
    val releasedAt: Long?
)

data class DeclarationItem(
    val id: String,
    val declarationId: String,
    val name: String,
    val hsCode: String?,
    val quantity: Double,
    val unit: String,
    val valueUsd: Double,
    val grossWeightKg: Double?,
    val netWeightKg: Double?,
    val dutyRate: Double?,
    val vatRate: Double?,
    val exciseRate: Double?,
    val dutyAmount: Double?,
    val vatAmount: Double?,
    val exciseAmount: Double?
)

enum class DeclarationStatus {
    DRAFT,
    READY,
    SUBMITTED,
    PAID,
    RELEASED,
    REJECTED
}

enum class Direction {
    ENTRY,
    EXIT
}

enum class TripPurpose {
    SERVICE,
    STUDY,
    WORK,
    TOURISM,
    FAMILY,
    MEDICAL,
    RESIDENCY,
    COMMERCE
}

data class Vehicle(
    val plate: String?,
    val type: String?,
    val brand: String?
)

data class PersonInfo(
    val surname: String,
    val name: String,
    val birthDate: String?,
    val gender: Gender?,
    val passportSeries: String?,
    val passportNumber: String?,
    val citizenship: String?,
    val residenceCountry: String?
)

enum class Gender {
    MALE,
    FEMALE,
    UNSPECIFIED
}

data class CalculationTotals(
    val totalValueUsd: Double,
    val totalDuty: Double,
    val totalVat: Double,
    val totalExcise: Double,
    val grandTotal: Double
)