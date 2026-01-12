package com.example.computer_shop.controller

import com.example.computer_shop.service.UserService
import jakarta.servlet.http.HttpSession
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam

@Controller
class AuthController(
    private val userService: UserService
) {

    @GetMapping("/login")
    fun loginPage(model: Model): String {
        model.addAttribute("title", "Вход")
        return "login"
    }

    @PostMapping("/login")
    fun login(
        @RequestParam login: String,
        @RequestParam password: String,
        session: HttpSession,
        model: Model
    ): String {
        return try {
            val client = userService.authenticate(login, password)
            if (client != null) {
                session.setAttribute("user", client)
                "redirect:/"
            } else {
                model.addAttribute("error", "Неверный логин или пароль")
                "login"
            }
        } catch (e: Exception) {
            model.addAttribute("error", "Ошибка при входе: ${e.message}")
            "login"
        }
    }

    @GetMapping("/register")
    fun registerPage(model: Model): String {
        model.addAttribute("title", "Регистрация")
        return "register"
    }

    @PostMapping("/register")
    fun register(
        @RequestParam first_name: String,
        @RequestParam last_name: String,
        @RequestParam email: String,
        @RequestParam login: String,
        @RequestParam password: String,
        model: Model
    ): String {
        return try {
            userService.register(first_name, last_name, email, login, password)
            "redirect:/login"
        } catch (e: IllegalArgumentException) {
            model.addAttribute("error", e.message)
            "register"
        } catch (e: Exception) {
            model.addAttribute("error", "Ошибка при регистрации: ${e.message}")
            "register"
        }
    }

    @GetMapping("/logout")
    fun logout(session: HttpSession): String {
        session.invalidate()
        return "redirect:/"
    }
}

