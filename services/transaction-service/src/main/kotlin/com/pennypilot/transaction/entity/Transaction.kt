package com.pennypilot.transaction.entity

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "transactions", indexes = [
    Index(name = "idx_user_created", columnList = "userId,createdAt"),
    Index(name = "idx_user_category", columnList = "userId,category")
])
class Transaction(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(nullable = false)
    val userId: UUID,

    @Column(nullable = false, precision = 15, scale = 2)
    val amount: BigDecimal,

    @Column(nullable = false)
    val currency: String = "USD",

    @Column(nullable = false)
    val category: String,

    val description: String? = null,

    val merchant: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val type: TransactionType = TransactionType.EXPENSE,

    @ElementCollection
    @CollectionTable(name = "transaction_tags", joinColumns = [JoinColumn(name = "transaction_id")])
    @MapKeyColumn(name = "tag_key")
    @Column(name = "tag_value")
    var tags: MutableMap<String, String> = mutableMapOf(),

    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),

    var updatedAt: Instant = Instant.now(),

    var isDeleted: Boolean = false
)

enum class TransactionType {
    EXPENSE, INCOME, TRANSFER
}
