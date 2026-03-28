package com.pennypilot.auth.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class RegisterRequest(
    @field:Email
    @field:NotBlank
    val email: String,

    @field:NotBlank
    @field:Size(min = 8, max = 128)
    val password: String,

    @field:NotBlank
    @field:Size(min = 1, max = 100)
    val displayName: String,

    val currency: String = "USD",
    val timezone: String = "UTC"
)

data class LoginRequest(
    @field:Email
    @field:NotBlank
    val email: String,

    @field:NotBlank
    val password: String
)

data class AuthResponse(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Long,
    val user: UserDto
)

data class UserDto(
    val id: String,
    val email: String,
    val displayName: String,
    val currency: String,
    val timezone: String
)

data class RefreshTokenRequest(
    @field:NotBlank
    val refreshToken: String
)

data class UpdateProfileRequest(
    val displayName: String?,
    val currency: String?,
    val timezone: String?
)
