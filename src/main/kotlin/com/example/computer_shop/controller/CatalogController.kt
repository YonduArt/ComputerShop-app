package com.example.computer_shop.controller

import com.example.computer_shop.dto.CategoryDto
import com.example.computer_shop.dto.ProductTypeDto
import com.example.computer_shop.dto.ProducerDto
import com.example.computer_shop.dto.UserDto
import com.example.computer_shop.model.Client
import com.example.computer_shop.service.ProductService
import com.example.computer_shop.service.UserService
import jakarta.servlet.http.HttpSession
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import java.math.BigDecimal

@Controller
class CatalogController(
    private val productService: ProductService,
    private val userService: UserService
) {

    @GetMapping("/catalog")
    fun catalog(
        @RequestParam(required = false) category_id: Long?,
        @RequestParam(required = false) type_id: Long?,
        @RequestParam(required = false) producer_id: Long?,
        @RequestParam(required = false) min_price: BigDecimal?,
        @RequestParam(required = false) max_price: BigDecimal?,
        @RequestParam(required = false) search: String?,
        session: HttpSession,
        model: Model
    ): String {
        val categories = productService.findAllCategories()
        val types = productService.findAllTypes()
        val producers = productService.findAllProducers()
        val searchQuery = if (search.isNullOrBlank()) null else search.trim()
        val products = productService.findProductsWithFilters(category_id, type_id, producer_id, null, min_price, max_price, searchQuery)

        val user = session.getAttribute("user") as? Client
        val userDto = user?.let {
            UserDto(
                clientId = it.clientId!!,
                firstName = it.firstName,
                lastName = it.lastName,
                email = it.email,
                registrationDate = it.registrationDate,
                isAdmin = it.isAdmin
            )
        }

        model.addAttribute("categories", categories)
        model.addAttribute("types", types)
        model.addAttribute("producers", producers)
        model.addAttribute("products", products)
        model.addAttribute("selectedCategory", category_id)
        model.addAttribute("selectedType", type_id)
        model.addAttribute("selectedProducer", producer_id)
        model.addAttribute("minPrice", min_price)
        model.addAttribute("maxPrice", max_price)
        model.addAttribute("searchQuery", searchQuery)
        model.addAttribute("user", userDto)
        model.addAttribute("title", "Каталог")

        return "catalog"
    }
}

