package com.example.computer_shop.model

import jakarta.persistence.*

@Entity
@Table(name = "payment_method")
class PaymentMethod {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    var paymentId: Long? = null

    @Column(name = "payment_name", nullable = false)
    var paymentName: String = ""

    @OneToMany(mappedBy = "paymentMethod", cascade = [CascadeType.ALL], orphanRemoval = true)
    var orders: MutableList<Order> = mutableListOf()
}

