package com.example.computer_shop.model

import jakarta.persistence.*

@Entity
@Table(name = "delivery_method")
class DeliveryMethod {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "delivery_id")
    var deliveryId: Long? = null

    @Column(name = "delivery_name", nullable = false)
    var deliveryName: String = ""

    @OneToMany(mappedBy = "deliveryMethod", cascade = [CascadeType.ALL], orphanRemoval = true)
    var orders: MutableList<Order> = mutableListOf()
}

