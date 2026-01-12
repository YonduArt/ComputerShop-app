package com.example.computer_shop.service

import com.example.computer_shop.model.Client

interface UserService {
    fun findByLogin(login: String): Client?
    fun findByEmail(email: String): Client?
    fun findById(id: Long): Client?
    fun register(firstName: String, lastName: String, email: String, login: String, password: String): Client
    fun updateProfile(clientId: Long, firstName: String, lastName: String, email: String): Client
    fun authenticate(login: String, password: String): Client?
}
