package com.pennypilot.budget.service

import com.pennypilot.budget.dto.*
import com.pennypilot.budget.entity.Budget
import com.pennypilot.budget.entity.BudgetPeriod
import com.pennypilot.budget.repository.BudgetRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneOffset
import java.util.UUID

@Service
class BudgetService(private val repository: BudgetRepository) {

    @Transactional
    fun createBudget(userId: UUID, request: CreateBudgetRequest): BudgetDto {
        val period = BudgetPeriod.valueOf(request.period.uppercase())
        val (start, end) = calculatePeriodRange(period)

        val budget = Budget(
            userId = userId,
            category = request.category,
            limitAmount = request.limitAmount,
            period = period,
            startDate = start,
            endDate = end,
            alertThresholdPercent = request.alertThresholdPercent
        )

        return repository.save(budget).toDto()
    }

    fun listBudgets(userId: UUID, period: String?): List<BudgetDto> {
        val budgets = if (period != null) {
            repository.findByUserIdAndPeriod(userId, BudgetPeriod.valueOf(period.uppercase()))
        } else {
            repository.findByUserId(userId)
        }
        return budgets.map { it.toDto() }
    }

    fun getBudget(userId: UUID, budgetId: UUID): BudgetDto {
        val budget = repository.findById(budgetId)
            .orElseThrow { IllegalArgumentException("Budget not found") }
        require(budget.userId == userId) { "Budget not found" }
        return budget.toDto()
    }

    @Transactional
    fun updateBudget(userId: UUID, budgetId: UUID, request: UpdateBudgetRequest): BudgetDto {
        val budget = repository.findById(budgetId)
            .orElseThrow { IllegalArgumentException("Budget not found") }
        require(budget.userId == userId) { "Budget not found" }

        request.limitAmount?.let { budget.limitAmount = it }
        request.alertThresholdPercent?.let { budget.alertThresholdPercent = it }
        budget.updatedAt = Instant.now()

        return repository.save(budget).toDto()
    }

    @Transactional
    fun deleteBudget(userId: UUID, budgetId: UUID) {
        val budget = repository.findById(budgetId)
            .orElseThrow { IllegalArgumentException("Budget not found") }
        require(budget.userId == userId) { "Budget not found" }
        repository.delete(budget)
    }

    @Transactional
    fun checkAndUpdateBudget(userId: UUID, category: String, expenseAmount: BigDecimal): BudgetCheckResult {
        val now = Instant.now()
        val budget = repository.findByUserIdAndCategoryAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            userId, category, now, now
        ) ?: return BudgetCheckResult(false, false, BigDecimal.ZERO, BigDecimal.ZERO, 0.0, null)

        budget.spentAmount = budget.spentAmount.add(expenseAmount)
        budget.updatedAt = now
        repository.save(budget)

        val percentage = budget.spentAmount.multiply(BigDecimal(100))
            .divide(budget.limitAmount, 2, RoundingMode.HALF_UP).toDouble()

        return BudgetCheckResult(
            thresholdExceeded = percentage >= budget.alertThresholdPercent,
            limitExceeded = budget.spentAmount >= budget.limitAmount,
            currentSpent = budget.spentAmount,
            limitAmount = budget.limitAmount,
            percentageUsed = percentage,
            budgetId = budget.id.toString()
        )
    }

    private fun calculatePeriodRange(period: BudgetPeriod): Pair<Instant, Instant> {
        val now = YearMonth.now()
        return when (period) {
            BudgetPeriod.MONTHLY -> {
                val start = now.atDay(1).atStartOfDay().toInstant(ZoneOffset.UTC)
                val end = now.atEndOfMonth().atTime(23, 59, 59).toInstant(ZoneOffset.UTC)
                start to end
            }
            BudgetPeriod.WEEKLY -> {
                val today = java.time.LocalDate.now()
                val start = today.with(java.time.DayOfWeek.MONDAY).atStartOfDay().toInstant(ZoneOffset.UTC)
                val end = today.with(java.time.DayOfWeek.SUNDAY).atTime(23, 59, 59).toInstant(ZoneOffset.UTC)
                start to end
            }
            BudgetPeriod.YEARLY -> {
                val start = java.time.LocalDate.of(now.year, 1, 1).atStartOfDay().toInstant(ZoneOffset.UTC)
                val end = java.time.LocalDate.of(now.year, 12, 31).atTime(23, 59, 59).toInstant(ZoneOffset.UTC)
                start to end
            }
            BudgetPeriod.CUSTOM -> {
                val start = Instant.now()
                val end = start.plusSeconds(30 * 24 * 3600L)
                start to end
            }
        }
    }

    private fun Budget.toDto(): BudgetDto {
        val remaining = limitAmount.subtract(spentAmount).coerceAtLeast(BigDecimal.ZERO)
        val percentage = if (limitAmount > BigDecimal.ZERO) {
            spentAmount.multiply(BigDecimal(100)).divide(limitAmount, 2, RoundingMode.HALF_UP).toDouble()
        } else 0.0

        val status = when {
            percentage >= 100 -> "EXCEEDED"
            percentage >= alertThresholdPercent -> "WARNING"
            else -> "UNDER"
        }

        return BudgetDto(
            id = id.toString(),
            userId = userId.toString(),
            category = category,
            limitAmount = limitAmount,
            spentAmount = spentAmount,
            remainingAmount = remaining,
            percentageUsed = percentage,
            period = period.name,
            startDate = startDate.toString(),
            endDate = endDate.toString(),
            alertThresholdPercent = alertThresholdPercent,
            status = status
        )
    }
}
