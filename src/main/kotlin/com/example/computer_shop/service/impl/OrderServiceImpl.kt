package com.example.computer_shop.service.impl

import com.example.computer_shop.dto.OrderDto
import com.example.computer_shop.dto.OrderItemDto as OrderItemDtoResponse
import com.example.computer_shop.model.*
import com.example.computer_shop.repository.*
import com.example.computer_shop.service.OrderService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate

@Service
@Transactional
class OrderServiceImpl(
    private val orderRepository: OrderRepository,
    private val orderItemRepository: OrderItemRepository,
    private val productRepository: ProductRepository,
    private val clientRepository: ClientRepository,
    private val deliveryMethodRepository: DeliveryMethodRepository,
    private val paymentMethodRepository: PaymentMethodRepository,
    private val orderStatusRepository: OrderStatusRepository
) : OrderService {
    
    override fun findOrdersByClientId(clientId: Long): List<Order> {
        return orderRepository.findByClientClientId(clientId)
    }

    override fun findOrdersByClientIdAsDto(clientId: Long): List<OrderDto> {
        return orderRepository.findByClientClientId(clientId).map { order ->
            OrderDto(
                orderId = order.orderId!!,
                orderDate = order.orderDate ?: LocalDate.now(),
                totalAmount = order.totalAmount,
                statusName = order.status?.statusName ?: "",
                statusId = order.status?.statusId ?: 0,
                items = order.orderItems.map { item ->
                    OrderItemDtoResponse(
                        productName = item.product?.productName ?: "",
                        quantity = item.quantity,
                        price = item.price
                    )
                }
            )
        }
    }

    override fun findOrderById(orderId: Long): Order? = orderRepository.findById(orderId).orElse(null)

    override fun createOrder(
        clientId: Long,
        items: List<OrderService.OrderItemDto>
    ): Order {
        val client = clientRepository.findById(clientId).orElseThrow { IllegalArgumentException("Клиент не найден") }

        val deliveryMethod = deliveryMethodRepository.findAll().firstOrNull()
            ?: run {
                val default = DeliveryMethod().apply { deliveryName = "Самовывоз" }
                deliveryMethodRepository.save(default)
            }

        val paymentMethod = paymentMethodRepository.findAll().firstOrNull()
            ?: run {
                val default = PaymentMethod().apply { paymentName = "Наличными" }
                paymentMethodRepository.save(default)
            }

        val status = orderStatusRepository.findByStatusName("В обработке")
            ?: orderStatusRepository.findAll().firstOrNull()
            ?: run {
                val default = OrderStatus().apply { statusName = "В обработке" }
                orderStatusRepository.save(default)
            }

        val order = Order().apply {
            this.client = client
            this.deliveryMethod = deliveryMethod
            this.paymentMethod = paymentMethod
            this.status = status
            this.orderDate = LocalDate.now()
            this.totalAmount = BigDecimal.ZERO
        }

        var totalAmount = BigDecimal.ZERO

        items.forEach { itemDto ->
            val product = productRepository.findById(itemDto.productId)
                .orElseThrow { IllegalArgumentException("Товар с ID ${itemDto.productId} не найден") }

            if (product.quantity < itemDto.quantity) {
                throw IllegalArgumentException("Недостаточно товара ${product.productName} на складе")
            }

            val price = product.purchasePrice + product.margin
            val orderItem = OrderItem().apply {
                this.order = order
                this.product = product
                this.quantity = itemDto.quantity
                this.price = price
            }

            order.orderItems.add(orderItem)
            totalAmount += price.multiply(BigDecimal.valueOf(itemDto.quantity.toLong()))

            product.quantity -= itemDto.quantity
            productRepository.save(product)
        }

        order.totalAmount = totalAmount
        return orderRepository.save(order)
    }

    override fun cancelOrder(orderId: Long, clientId: Long): Boolean {
        val order = findOrderById(orderId) ?: return false
        if (order.client?.clientId != clientId) return false

        val cancelledStatus = orderStatusRepository.findByStatusName("Отменен")
            ?: return false

        order.status = cancelledStatus

        order.orderItems.forEach { item ->
            val product = item.product
            if (product != null) {
                product.quantity += item.quantity
                productRepository.save(product)
            }
        }

        orderRepository.save(order)
        return true
    }

    override fun updateOrderStatus(orderId: Long, statusId: Long) {
        val order = findOrderById(orderId) ?: throw IllegalArgumentException("Заказ не найден")
        val status = orderStatusRepository.findById(statusId).orElseThrow { IllegalArgumentException("Статус не найден") }
        order.status = status
        orderRepository.save(order)
    }
}

