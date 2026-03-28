package com.pennypilot.budget.controller

import com.pennypilot.budget.dto.*
import com.pennypilot.budget.service.BudgetService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/v1/budgets")
class BudgetController(private val service: BudgetService) {

    @PostMapping
    fun create(
        @RequestHeader("X-User-Id") userId: String,
        @Valid @RequestBody request: CreateBudgetRequest
    ): ResponseEntity<BudgetDto> {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(service.createBudget(UUID.fromString(userId), request))
    }

    @GetMapping
    fun list(
        @RequestHeader("X-User-Id") userId: String,
        @RequestParam(required = false) period: String?
    ): ResponseEntity<List<BudgetDto>> {
        return ResponseEntity.ok(service.listBudgets(UUID.fromString(userId), period))
    }

    @GetMapping("/{id}")
    fun get(
        @RequestHeader("X-User-Id") userId: String,
        @PathVariable id: String
    ): ResponseEntity<BudgetDto> {
        return ResponseEntity.ok(service.getBudget(UUID.fromString(userId), UUID.fromString(id)))
    }

    @PatchMapping("/{id}")
    fun update(
        @RequestHeader("X-User-Id") userId: String,
        @PathVariable id: String,
        @Valid @RequestBody request: UpdateBudgetRequest
    ): ResponseEntity<BudgetDto> {
        return ResponseEntity.ok(service.updateBudget(UUID.fromString(userId), UUID.fromString(id), request))
    }

    @DeleteMapping("/{id}")
    fun delete(
        @RequestHeader("X-User-Id") userId: String,
        @PathVariable id: String
    ): ResponseEntity<Void> {
        service.deleteBudget(UUID.fromString(userId), UUID.fromString(id))
        return ResponseEntity.noContent().build()
    }
}
