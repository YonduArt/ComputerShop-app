package com.example.computer_shop.dto

import java.math.BigDecimal
import java.time.LocalDate

data class OrderDto(
    val orderId: Long,
    val orderDate: LocalDate,
    val totalAmount: BigDecimal,
    val statusName: String,
    val statusId: Long,
    val items: List<OrderItemDto>
)

data class OrderItemDto(
    val productName: String,
    val quantity: Int,
    val price: BigDecimal
)

