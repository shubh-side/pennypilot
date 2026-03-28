package com.pennypilot.transaction.repository

import com.pennypilot.transaction.entity.Transaction
import com.pennypilot.transaction.entity.TransactionType
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.time.Instant
import java.util.UUID

interface TransactionRepository : JpaRepository<Transaction, UUID> {

    fun findByUserIdAndIsDeletedFalse(userId: UUID, pageable: Pageable): Page<Transaction>

    fun findByUserIdAndCategoryAndIsDeletedFalse(
        userId: UUID, category: String, pageable: Pageable
    ): Page<Transaction>

    fun findByUserIdAndCreatedAtBetweenAndIsDeletedFalse(
        userId: UUID, start: Instant, end: Instant, pageable: Pageable
    ): Page<Transaction>

    @Query("""
        SELECT t.category, SUM(t.amount), COUNT(t) 
        FROM Transaction t 
        WHERE t.userId = :userId 
          AND t.type = :type
          AND t.createdAt BETWEEN :start AND :end 
          AND t.isDeleted = false
        GROUP BY t.category
    """)
    fun getCategorySummary(
        userId: UUID, type: TransactionType, start: Instant, end: Instant
    ): List<Array<Any>>

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0) 
        FROM Transaction t 
        WHERE t.userId = :userId 
          AND t.type = :type
          AND t.createdAt BETWEEN :start AND :end 
          AND t.isDeleted = false
    """)
    fun getTotalByType(userId: UUID, type: TransactionType, start: Instant, end: Instant): java.math.BigDecimal
}
