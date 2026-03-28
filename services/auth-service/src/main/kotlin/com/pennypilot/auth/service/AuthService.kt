package com.pennypilot.auth.service

import com.pennypilot.auth.dto.*
import com.pennypilot.auth.entity.User
import com.pennypilot.auth.repository.UserRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService
) {
    @Transactional
    fun register(request: RegisterRequest): AuthResponse {
        if (userRepository.existsByEmail(request.email)) {
            throw IllegalArgumentException("Email already registered")
        }

        val user = User(
            email = request.email,
            passwordHash = passwordEncoder.encode(request.password),
            displayName = request.displayName,
            currency = request.currency,
            timezone = request.timezone
        )

        val savedUser = userRepository.save(user)
        return generateAuthResponse(savedUser)
    }

    fun login(request: LoginRequest): AuthResponse {
        val user = userRepository.findByEmail(request.email)
            ?: throw IllegalArgumentException("Invalid credentials")

        if (!passwordEncoder.matches(request.password, user.passwordHash)) {
            throw IllegalArgumentException("Invalid credentials")
        }

        return generateAuthResponse(user)
    }

    fun refreshToken(refreshToken: String): AuthResponse {
        val userId = jwtService.validateRefreshToken(refreshToken)
        val user = userRepository.findById(UUID.fromString(userId))
            .orElseThrow { IllegalArgumentException("User not found") }
        return generateAuthResponse(user)
    }

    fun getUserById(userId: UUID): UserDto {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found") }
        return user.toDto()
    }

    @Transactional
    fun updateProfile(userId: UUID, request: UpdateProfileRequest): UserDto {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found") }

        request.displayName?.let { user.displayName = it }
        request.currency?.let { user.currency = it }
        request.timezone?.let { user.timezone = it }
        user.updatedAt = Instant.now()

        return userRepository.save(user).toDto()
    }

    private fun generateAuthResponse(user: User): AuthResponse {
        val accessToken = jwtService.generateAccessToken(user)
        val refreshToken = jwtService.generateRefreshToken(user)
        return AuthResponse(
            accessToken = accessToken,
            refreshToken = refreshToken,
            expiresIn = jwtService.accessTokenExpiration,
            user = user.toDto()
        )
    }

    private fun User.toDto() = UserDto(
        id = id.toString(),
        email = email,
        displayName = displayName,
        currency = currency,
        timezone = timezone
    )
}
