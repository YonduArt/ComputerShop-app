package com.example.computer_shop.model

import jakarta.persistence.*

@Entity
@Table(name = "order_status")
class OrderStatus {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "status_id")
    var statusId: Long? = null

    @Column(name = "status_name", nullable = false)
    var statusName: String = ""

    @OneToMany(mappedBy = "status", cascade = [CascadeType.ALL], orphanRemoval = true)
    var orders: MutableList<Order> = mutableListOf()
}

