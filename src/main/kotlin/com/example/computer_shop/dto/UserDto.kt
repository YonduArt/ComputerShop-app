package com.example.computer_shop.dto

import java.time.LocalDate

data class UserDto(
    val clientId: Long,
    val firstName: String?,
    val lastName: String?,
    val email: String?,
    val registrationDate: LocalDate?,
    val isAdmin: Boolean
)

