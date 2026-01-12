package com.example.computer_shop.controller

import com.example.computer_shop.model.Client
import com.example.computer_shop.service.OrderService
import com.example.computer_shop.service.UserService
import jakarta.servlet.http.HttpSession
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*

@Controller
class ProfileController(
    private val userService: UserService,
    private val orderService: OrderService
) {

    @GetMapping("/profile")
    fun profile(session: HttpSession, model: Model): String {
        val user = session.getAttribute("user") as? Client ?: return "redirect:/login"
        
        return try {
            val clientId = user.clientId ?: throw IllegalStateException("ID пользователя не найден")
            val orders = orderService.findOrdersByClientIdAsDto(clientId)
            val userDto = com.example.computer_shop.dto.UserDto(
                clientId = user.clientId!!,
                firstName = user.firstName ?: "",
                lastName = user.lastName ?: "",
                email = user.email ?: "",
                registrationDate = user.registrationDate,
                isAdmin = user.isAdmin
            )
            model.addAttribute("user", userDto)
            model.addAttribute("orders", orders)
            model.addAttribute("title", "Личный кабинет")
            "profile"
        } catch (e: Exception) {
            model.addAttribute("error", "Ошибка при загрузке профиля: ${e.message}")
            "profile"
        }
    }

    @PostMapping("/profile/update")
    fun updateProfile(
        @RequestParam first_name: String,
        @RequestParam last_name: String,
        @RequestParam email: String,
        session: HttpSession,
        model: Model
    ): String {
        val user = session.getAttribute("user") as? Client ?: return "redirect:/login"
        
        return try {
            val updatedUser = userService.updateProfile(user.clientId!!, first_name, last_name, email)
            session.setAttribute("user", updatedUser)
            "redirect:/profile"
        } catch (e: Exception) {
            model.addAttribute("error", "Ошибка при обновлении профиля: ${e.message}")
            "profile"
        }
    }

    @PostMapping("/profile/order/cancel")
    @ResponseBody
    fun cancelOrder(
        @RequestParam order_id: Long,
        session: HttpSession
    ): ResponseEntity<Map<String, Any>> {
        val user = session.getAttribute("user") as? Client ?: return ResponseEntity.badRequest().body(mapOf<String, Any>("success" to false, "error" to "Не авторизован"))
        
        val success = orderService.cancelOrder(order_id, user.clientId!!)
        return if (success) {
            ResponseEntity.ok(mapOf<String, Any>("success" to true))
        } else {
            ResponseEntity.badRequest().body(mapOf<String, Any>("success" to false, "error" to "Не удалось отменить заказ"))
        }
    }
}

