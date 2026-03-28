package com.pennypilot.analytics.dto

import java.time.Instant

data class SpendingTrendRequest(
    val startDate: Instant,
    val endDate: Instant,
    val granularity: String = "DAILY"
)

data class SpendingTrendDto(val dataPoints: List<DataPointDto>)

data class DataPointDto(
    val date: String,
    val amount: Double,
    val label: String
)

data class CategoryBreakdownRequest(
    val startDate: Instant,
    val endDate: Instant
)

data class CategoryBreakdownDto(
    val categories: List<CategorySliceDto>,
    val total: Double
)

data class CategorySliceDto(
    val category: String,
    val amount: Double,
    val percentage: Double
)

data class MonthlyComparisonDto(val months: List<MonthDataDto>)

data class MonthDataDto(
    val month: String,
    val income: Double,
    val expense: Double,
    val savings: Double
)

data class TransactionEventDto(
    val transactionId: String,
    val userId: String,
    val amount: Double,
    val category: String,
    val type: String,
    val createdAt: String
)
