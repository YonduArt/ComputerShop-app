package com.example.computer_shop.config

import com.example.computer_shop.dto.UserDto
import com.example.computer_shop.model.Client
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.stereotype.Component
import org.springframework.web.servlet.HandlerInterceptor
import org.springframework.web.servlet.ModelAndView
import org.springframework.web.servlet.config.annotation.InterceptorRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

@Component
class UserInterceptor : HandlerInterceptor {
    override fun postHandle(
        request: HttpServletRequest,
        response: HttpServletResponse,
        handler: Any,
        modelAndView: ModelAndView?
    ) {
        if (modelAndView != null) {
            val client = request.session.getAttribute("user") as? Client
            val userDto = client?.let {
                UserDto(
                    clientId = it.clientId!!,
                    firstName = it.firstName,
                    lastName = it.lastName,
                    email = it.email,
                    registrationDate = it.registrationDate,
                    isAdmin = it.isAdmin
                )
            }
            modelAndView.addObject("user", userDto)
        }
    }
}

@Component
class WebConfig(private val userInterceptor: UserInterceptor) : WebMvcConfigurer {
    override fun addInterceptors(registry: InterceptorRegistry) {
        registry.addInterceptor(userInterceptor)
    }
}

