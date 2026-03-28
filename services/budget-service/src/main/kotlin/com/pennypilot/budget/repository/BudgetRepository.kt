package com.pennypilot.budget.repository

import com.pennypilot.budget.entity.Budget
import com.pennypilot.budget.entity.BudgetPeriod
import org.springframework.data.jpa.repository.JpaRepository
import java.time.Instant
import java.util.UUID

interface BudgetRepository : JpaRepository<Budget, UUID> {
    fun findByUserId(userId: UUID): List<Budget>
    fun findByUserIdAndPeriod(userId: UUID, period: BudgetPeriod): List<Budget>
    fun findByUserIdAndCategory(userId: UUID, category: String): List<Budget>
    fun findByUserIdAndCategoryAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
        userId: UUID, category: String, now1: Instant, now2: Instant
    ): Budget?
}
