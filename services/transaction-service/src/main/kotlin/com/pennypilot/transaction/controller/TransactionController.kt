package com.pennypilot.transaction.controller

import com.pennypilot.transaction.dto.*
import com.pennypilot.transaction.service.TransactionService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.Instant
import java.util.UUID

@RestController
@RequestMapping("/api/v1/transactions")
class TransactionController(private val service: TransactionService) {

    @PostMapping
    fun create(
        @RequestHeader("X-User-Id") userId: String,
        @Valid @RequestBody request: CreateTransactionRequest
    ): ResponseEntity<TransactionDto> {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(service.createTransaction(UUID.fromString(userId), request))
    }

    @GetMapping("/{id}")
    fun get(
        @RequestHeader("X-User-Id") userId: String,
        @PathVariable id: String
    ): ResponseEntity<TransactionDto> {
        return ResponseEntity.ok(service.getTransaction(UUID.fromString(userId), UUID.fromString(id)))
    }

    @GetMapping
    fun list(
        @RequestHeader("X-User-Id") userId: String,
        @RequestParam(required = false) category: String?,
        @RequestParam(required = false) startDate: String?,
        @RequestParam(required = false) endDate: String?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") pageSize: Int
    ): ResponseEntity<TransactionPageDto> {
        return ResponseEntity.ok(
            service.listTransactions(
                UUID.fromString(userId),
                category,
                startDate?.let { Instant.parse(it) },
                endDate?.let { Instant.parse(it) },
                page,
                pageSize
            )
        )
    }

    @PatchMapping("/{id}")
    fun update(
        @RequestHeader("X-User-Id") userId: String,
        @PathVariable id: String,
        @Valid @RequestBody request: UpdateTransactionRequest
    ): ResponseEntity<TransactionDto> {
        return ResponseEntity.ok(
            service.updateTransaction(UUID.fromString(userId), UUID.fromString(id), request)
        )
    }

    @DeleteMapping("/{id}")
    fun delete(
        @RequestHeader("X-User-Id") userId: String,
        @PathVariable id: String
    ): ResponseEntity<Void> {
        service.deleteTransaction(UUID.fromString(userId), UUID.fromString(id))
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/summary")
    fun summary(
        @RequestHeader("X-User-Id") userId: String,
        @RequestParam startDate: String,
        @RequestParam endDate: String
    ): ResponseEntity<SpendingSummaryDto> {
        return ResponseEntity.ok(
            service.getSpendingSummary(
                UUID.fromString(userId),
                Instant.parse(startDate),
                Instant.parse(endDate)
            )
        )
    }
}
