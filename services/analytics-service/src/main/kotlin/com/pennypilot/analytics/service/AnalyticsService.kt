package com.pennypilot.analytics.service

import com.pennypilot.analytics.dto.*
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.stereotype.Service
import java.time.Duration
import java.util.UUID

@Service
class AnalyticsService(
    private val redisTemplate: RedisTemplate<String, String>
) {
    fun getSpendingTrend(userId: UUID, request: SpendingTrendRequest): SpendingTrendDto {
        // Aggregated from Kafka events stored in Redis sorted sets
        val key = "analytics:trend:$userId:${request.granularity}"
        val ops = redisTemplate.opsForZSet()
        val startScore = request.startDate.toEpochMilli().toDouble()
        val endScore = request.endDate.toEpochMilli().toDouble()

        val rawData = ops.rangeByScoreWithScores(key, startScore, endScore)

        val dataPoints = rawData?.map { tuple ->
            DataPointDto(
                date = java.time.Instant.ofEpochMilli(tuple.score?.toLong() ?: 0).toString(),
                amount = tuple.value?.toDoubleOrNull() ?: 0.0,
                label = ""
            )
        } ?: emptyList()

        return SpendingTrendDto(dataPoints = dataPoints)
    }

    fun getCategoryBreakdown(userId: UUID, request: CategoryBreakdownRequest): CategoryBreakdownDto {
        val key = "analytics:categories:$userId:${request.startDate.toEpochMilli()}"
        val ops = redisTemplate.opsForHash<String, String>()
        val data = ops.entries(key)

        val total = data.values.sumOf { it.toDoubleOrNull() ?: 0.0 }
        val categories = data.map { (category, amount) ->
            val amountVal = amount.toDoubleOrNull() ?: 0.0
            CategorySliceDto(
                category = category,
                amount = amountVal,
                percentage = if (total > 0) (amountVal / total * 100) else 0.0
            )
        }.sortedByDescending { it.amount }

        return CategoryBreakdownDto(categories = categories, total = total)
    }

    fun getMonthlyComparison(userId: UUID, months: Int): MonthlyComparisonDto {
        val monthDataList = (0 until months).map { offset ->
            val yearMonth = java.time.YearMonth.now().minusMonths(offset.toLong())
            val key = "analytics:monthly:$userId:$yearMonth"
            val ops = redisTemplate.opsForHash<String, String>()
            val data = ops.entries(key)

            MonthDataDto(
                month = yearMonth.toString(),
                income = data["income"]?.toDoubleOrNull() ?: 0.0,
                expense = data["expense"]?.toDoubleOrNull() ?: 0.0,
                savings = (data["income"]?.toDoubleOrNull() ?: 0.0) - (data["expense"]?.toDoubleOrNull() ?: 0.0)
            )
        }.reversed()

        return MonthlyComparisonDto(months = monthDataList)
    }

    fun recordTransaction(event: TransactionEventDto) {
        val userId = event.userId
        val yearMonth = java.time.YearMonth.now()

        // Update monthly totals
        val monthlyKey = "analytics:monthly:$userId:$yearMonth"
        val ops = redisTemplate.opsForHash<String, String>()
        val field = if (event.type == "INCOME") "income" else "expense"
        ops.increment(monthlyKey, field, event.amount)
        redisTemplate.expire(monthlyKey, Duration.ofDays(400))

        // Update category breakdown
        if (event.type == "EXPENSE") {
            val catKey = "analytics:categories:$userId:current"
            ops.increment(catKey, event.category, event.amount)
            redisTemplate.expire(catKey, Duration.ofDays(35))
        }
    }
}
