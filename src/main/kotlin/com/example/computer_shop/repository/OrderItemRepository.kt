package com.example.computer_shop.repository

import com.example.computer_shop.model.OrderItem
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface OrderItemRepository : JpaRepository<OrderItem, Long> {
    fun findByOrderOrderId(orderId: Long): List<OrderItem>
}

