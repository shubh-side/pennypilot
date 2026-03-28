package com.pennypilot.budget.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import java.math.BigDecimal

data class CreateBudgetRequest(
    @field:NotBlank val category: String,
    @field:NotNull @field:Positive val limitAmount: BigDecimal,
    val period: String = "MONTHLY",
    val alertThresholdPercent: Double = 80.0
)

data class UpdateBudgetRequest(
    val limitAmount: BigDecimal? = null,
    val alertThresholdPercent: Double? = null
)

data class BudgetDto(
    val id: String,
    val userId: String,
    val category: String,
    val limitAmount: BigDecimal,
    val spentAmount: BigDecimal,
    val remainingAmount: BigDecimal,
    val percentageUsed: Double,
    val period: String,
    val startDate: String,
    val endDate: String,
    val alertThresholdPercent: Double,
    val status: String // UNDER, WARNING, EXCEEDED
)

data class BudgetCheckResult(
    val thresholdExceeded: Boolean,
    val limitExceeded: Boolean,
    val currentSpent: BigDecimal,
    val limitAmount: BigDecimal,
    val percentageUsed: Double,
    val budgetId: String?
)
