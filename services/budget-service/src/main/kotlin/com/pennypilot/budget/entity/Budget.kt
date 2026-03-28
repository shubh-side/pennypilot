package com.pennypilot.budget.entity

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "budgets", indexes = [
    Index(name = "idx_budget_user", columnList = "userId"),
    Index(name = "idx_budget_user_category", columnList = "userId,category")
])
class Budget(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(nullable = false)
    val userId: UUID,

    @Column(nullable = false)
    val category: String,

    @Column(nullable = false, precision = 15, scale = 2)
    var limitAmount: BigDecimal,

    @Column(nullable = false, precision = 15, scale = 2)
    var spentAmount: BigDecimal = BigDecimal.ZERO,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val period: BudgetPeriod = BudgetPeriod.MONTHLY,

    @Column(nullable = false)
    val startDate: Instant,

    @Column(nullable = false)
    val endDate: Instant,

    @Column(nullable = false)
    var alertThresholdPercent: Double = 80.0,

    var alertSent: Boolean = false,

    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),

    var updatedAt: Instant = Instant.now()
)

enum class BudgetPeriod {
    WEEKLY, MONTHLY, YEARLY, CUSTOM
}
