package com.vireon.customs.domain.model

data class Document(
    val id: String,
    val declarationId: String?,
    val type: DocumentType,
    val name: String,
    val mimeType: String,
    val sizeBytes: Long,
    val s3Key: String?,
    val ocrStatus: OcrStatus,
    val ocrResult: OcrResult?,
    val createdAt: Long
)

enum class DocumentType {
    INVOICE,
    PACKING_LIST,
    CERTIFICATE,
    CONTRACT,
    OTHER
}

enum class OcrStatus {
    PENDING,
    PROCESSING,
    COMPLETED,
    FAILED
}

data class OcrResult(
    val documentId: String,
    val fields: Map<String, String>,
    val tableData: List<Map<String, String>>?,
    val confidence: Double
)