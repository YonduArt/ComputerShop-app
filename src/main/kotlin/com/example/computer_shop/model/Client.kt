package com.example.computer_shop.model

import jakarta.persistence.*
import java.time.LocalDate

@Entity
@Table(name = "client")
class Client {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "client_id")
    var clientId: Long? = null

    @Column(name = "first_name", nullable = false)
    var firstName: String = ""

    @Column(name = "last_name", nullable = false)
    var lastName: String = ""

    @Column(name = "birthday")
    var birthday: LocalDate? = null

    @Column(name = "registration_date")
    var registrationDate: LocalDate? = null

    @Column(name = "login", nullable = false, unique = true)
    var login: String = ""

    @Column(name = "password", nullable = false)
    var password: String = ""

    @Column(name = "email", nullable = false)
    var email: String = ""

    @Column(name = "is_admin")
    var isAdmin: Boolean = false

    @OneToMany(mappedBy = "client", cascade = [CascadeType.ALL], orphanRemoval = true)
    var orders: MutableList<Order> = mutableListOf()
}

