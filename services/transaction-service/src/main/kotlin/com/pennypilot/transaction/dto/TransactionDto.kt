package com.pennypilot.transaction.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import java.math.BigDecimal

data class CreateTransactionRequest(
    @field:NotNull
    @field:Positive
    val amount: BigDecimal,

    val currency: String = "USD",

    @field:NotBlank
    val category: String,

    val description: String? = null,
    val merchant: String? = null,
    val type: String = "EXPENSE",
    val tags: Map<String, String> = emptyMap()
)

data class UpdateTransactionRequest(
    val amount: BigDecimal? = null,
    val category: String? = null,
    val description: String? = null,
    val merchant: String? = null,
    val tags: Map<String, String>? = null
)

data class TransactionDto(
    val id: String,
    val userId: String,
    val amount: BigDecimal,
    val currency: String,
    val category: String,
    val description: String?,
    val merchant: String?,
    val type: String,
    val tags: Map<String, String>,
    val createdAt: String
)

data class TransactionPageDto(
    val transactions: List<TransactionDto>,
    val totalCount: Long,
    val page: Int,
    val pageSize: Int,
    val totalPages: Int
)

data class SpendingSummaryDto(
    val totalIncome: BigDecimal,
    val totalExpense: BigDecimal,
    val net: BigDecimal,
    val categories: List<CategorySummaryDto>
)

data class CategorySummaryDto(
    val category: String,
    val total: BigDecimal,
    val count: Long,
    val percentage: Double
)
