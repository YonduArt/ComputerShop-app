package com.example.computer_shop.controller

import com.example.computer_shop.model.Client
import com.example.computer_shop.service.OrderService
import jakarta.servlet.http.HttpSession
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/order")
class OrderController(
    private val orderService: OrderService
) {

    @PostMapping("/create")
    fun createOrder(
        @RequestBody request: Map<String, Any>,
        session: HttpSession
    ): ResponseEntity<Map<String, Any>> {
        val user = session.getAttribute("user") as? Client ?: return ResponseEntity.badRequest().body(mapOf<String, Any>("success" to false, "error" to "Не авторизован"))
        
        if (user.isAdmin) {
            return ResponseEntity.badRequest().body(mapOf<String, Any>("success" to false, "error" to "Администратор не может создавать заказы"))
        }

        @Suppress("UNCHECKED_CAST")
        val items = (request["items"] as? List<Map<String, Any>>)?.map {
            val productId = (it["id"] as? Number)?.toLong() ?: throw IllegalArgumentException("Неверный ID товара")
            val quantity = (it["qty"] as? Number)?.toInt() ?: throw IllegalArgumentException("Неверное количество товара")
            val price = try {
                java.math.BigDecimal(it["price"].toString())
            } catch (e: Exception) {
                throw IllegalArgumentException("Неверная цена товара: ${it["price"]}")
            }
            OrderService.OrderItemDto(productId, quantity, price)
        } ?: emptyList()

        if (items.isEmpty()) {
            return ResponseEntity.badRequest().body(mapOf<String, Any>("success" to false, "error" to "Корзина пуста"))
        }

        return try {
            val order = orderService.createOrder(user.clientId!!, items)
            ResponseEntity.ok(mapOf<String, Any>("success" to true, "order_id" to (order.orderId ?: 0)))
        } catch (e: IllegalArgumentException) {
            val errorMessage: String = e.message ?: "Ошибка при создании заказа"
            ResponseEntity.badRequest().body(mapOf<String, Any>("success" to false, "error" to errorMessage))
        } catch (e: Exception) {
            e.printStackTrace()
            val errorMessage: String = e.message ?: "Внутренняя ошибка сервера"
            ResponseEntity.status(500).body(mapOf<String, Any>("success" to false, "error" to errorMessage))
        }
    }
}

