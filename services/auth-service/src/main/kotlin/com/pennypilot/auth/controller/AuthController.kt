package com.pennypilot.auth.controller

import com.pennypilot.auth.dto.*
import com.pennypilot.auth.service.AuthService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/v1/auth")
class AuthController(private val authService: AuthService) {

    @PostMapping("/register")
    fun register(@Valid @RequestBody request: RegisterRequest): ResponseEntity<AuthResponse> {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request))
    }

    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): ResponseEntity<AuthResponse> {
        return ResponseEntity.ok(authService.login(request))
    }

    @PostMapping("/refresh")
    fun refresh(@Valid @RequestBody request: RefreshTokenRequest): ResponseEntity<AuthResponse> {
        return ResponseEntity.ok(authService.refreshToken(request.refreshToken))
    }

    @GetMapping("/me")
    fun getProfile(@AuthenticationPrincipal userId: String): ResponseEntity<UserDto> {
        return ResponseEntity.ok(authService.getUserById(UUID.fromString(userId)))
    }

    @PatchMapping("/me")
    fun updateProfile(
        @AuthenticationPrincipal userId: String,
        @Valid @RequestBody request: UpdateProfileRequest
    ): ResponseEntity<UserDto> {
        return ResponseEntity.ok(authService.updateProfile(UUID.fromString(userId), request))
    }
}
