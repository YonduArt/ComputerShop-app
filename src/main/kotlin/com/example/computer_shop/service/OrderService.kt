package com.example.computer_shop.service

import com.example.computer_shop.dto.OrderDto
import com.example.computer_shop.model.Order
import java.math.BigDecimal

interface OrderService {
    fun findOrdersByClientId(clientId: Long): List<Order>
    fun findOrdersByClientIdAsDto(clientId: Long): List<OrderDto>
    fun findOrderById(orderId: Long): Order?
    fun createOrder(clientId: Long, items: List<OrderItemDto>): Order
    fun cancelOrder(orderId: Long, clientId: Long): Boolean
    fun updateOrderStatus(orderId: Long, statusId: Long)
    
    data class OrderItemDto(
        val productId: Long,
        val quantity: Int,
        val price: BigDecimal
    )
}
