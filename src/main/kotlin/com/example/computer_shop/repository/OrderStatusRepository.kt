package com.example.computer_shop.repository

import com.example.computer_shop.model.OrderStatus
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface OrderStatusRepository : JpaRepository<OrderStatus, Long> {
    fun findByStatusName(statusName: String): OrderStatus?
}

