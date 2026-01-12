package com.example.computer_shop.controller

import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping

@Controller
class MainController {

    @GetMapping("/")
    fun index(model: Model): String {
        model.addAttribute("title", "Главная")
        return "index"
    }

    @GetMapping("/about")
    fun about(model: Model): String {
        model.addAttribute("title", "О нас")
        return "about"
    }
}

