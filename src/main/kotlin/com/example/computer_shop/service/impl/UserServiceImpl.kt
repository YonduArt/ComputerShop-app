package com.example.computer_shop.service.impl

import com.example.computer_shop.model.Client
import com.example.computer_shop.repository.ClientRepository
import com.example.computer_shop.service.UserService
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
@Transactional
class UserServiceImpl(
    private val clientRepository: ClientRepository,
    private val passwordEncoder: PasswordEncoder
) : UserService {
    
    override fun findByLogin(login: String): Client? = clientRepository.findByLogin(login)

    override fun findByEmail(email: String): Client? = clientRepository.findByEmail(email)

    override fun findById(id: Long): Client? = clientRepository.findById(id).orElse(null)

    override fun register(firstName: String, lastName: String, email: String, login: String, password: String): Client {
        if (findByLogin(login) != null) {
            throw IllegalArgumentException("Пользователь с таким логином уже существует")
        }
        if (findByEmail(email) != null) {
            throw IllegalArgumentException("Пользователь с таким email уже существует")
        }

        val encodedPassword: String = passwordEncoder.encode(password) as String
        val client = Client().apply {
            this.firstName = firstName
            this.lastName = lastName
            this.email = email
            this.login = login
            this.password = encodedPassword
            this.registrationDate = LocalDate.now()
        }

        return clientRepository.save(client)
    }

    override fun updateProfile(clientId: Long, firstName: String, lastName: String, email: String): Client {
        val client = findById(clientId) ?: throw IllegalArgumentException("Пользователь не найден")
        
        val existingClientByEmail = findByEmail(email)
        if (existingClientByEmail != null && existingClientByEmail.clientId != clientId) {
            throw IllegalArgumentException("Пользователь с таким email уже существует")
        }

        client.firstName = firstName
        client.lastName = lastName
        client.email = email

        return clientRepository.save(client)
    }

    override fun authenticate(login: String, password: String): Client? {
        val client = findByLogin(login) ?: return null

        println("Попытка входа для пользователя: $login")
        println("Пароль в БД (первые 20 символов): ${client.password.take(20)}...")
        println("Длина пароля в БД: ${client.password.length}")
        
        // Проверяем, закодирован ли пароль
        val isPasswordEncoded = client.password.startsWith("$2") && client.password.length > 50
        
        val matches = if (isPasswordEncoded) {
            passwordEncoder.matches(password, client.password)
        } else {
            password == client.password
        }
        
        println("Пароль закодирован: $isPasswordEncoded, Совпадение: $matches")
        
        if (!matches && !isPasswordEncoded) {
            val encodedPassword: String = passwordEncoder.encode(password) as String
            if (passwordEncoder.matches(password, encodedPassword)) {
                client.password = encodedPassword
                clientRepository.save(client)
                println("Пароль обновлен на закодированный формат")
                return client
            }
        }
        
        return if (matches) client else null
    }
}

