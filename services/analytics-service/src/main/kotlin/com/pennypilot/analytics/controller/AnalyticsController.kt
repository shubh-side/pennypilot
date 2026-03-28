package com.pennypilot.analytics.controller

import com.pennypilot.analytics.dto.*
import com.pennypilot.analytics.service.AnalyticsService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.Instant
import java.util.UUID

@RestController
@RequestMapping("/api/v1/analytics")
class AnalyticsController(private val service: AnalyticsService) {

    @GetMapping("/trend")
    fun getSpendingTrend(
        @RequestHeader("X-User-Id") userId: String,
        @RequestParam startDate: String,
        @RequestParam endDate: String,
        @RequestParam(defaultValue = "DAILY") granularity: String
    ): ResponseEntity<SpendingTrendDto> {
        return ResponseEntity.ok(
            service.getSpendingTrend(
                UUID.fromString(userId),
                SpendingTrendRequest(Instant.parse(startDate), Instant.parse(endDate), granularity)
            )
        )
    }

    @GetMapping("/categories")
    fun getCategoryBreakdown(
        @RequestHeader("X-User-Id") userId: String,
        @RequestParam startDate: String,
        @RequestParam endDate: String
    ): ResponseEntity<CategoryBreakdownDto> {
        return ResponseEntity.ok(
            service.getCategoryBreakdown(
                UUID.fromString(userId),
                CategoryBreakdownRequest(Instant.parse(startDate), Instant.parse(endDate))
            )
        )
    }

    @GetMapping("/monthly")
    fun getMonthlyComparison(
        @RequestHeader("X-User-Id") userId: String,
        @RequestParam(defaultValue = "6") months: Int
    ): ResponseEntity<MonthlyComparisonDto> {
        return ResponseEntity.ok(service.getMonthlyComparison(UUID.fromString(userId), months))
    }
}
