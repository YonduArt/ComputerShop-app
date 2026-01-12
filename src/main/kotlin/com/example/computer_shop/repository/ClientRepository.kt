package com.example.computer_shop.repository

import com.example.computer_shop.model.Client
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface ClientRepository : JpaRepository<Client, Long> {
    fun findByLogin(login: String): Client?
    fun findByEmail(email: String): Client?
}

