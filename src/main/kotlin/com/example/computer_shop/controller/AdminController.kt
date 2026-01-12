package com.example.computer_shop.controller

import com.example.computer_shop.model.Client
import com.example.computer_shop.service.AdminService
import jakarta.servlet.http.HttpSession
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal

@Controller
class AdminController(
    private val adminService: AdminService
) {

    @GetMapping("/admin")
    fun adminPage(session: HttpSession, model: Model): String {
        val user = session.getAttribute("user") as? Client ?: return "redirect:/login"
        if (!user.isAdmin) return "redirect:/"
        
        return "admin"
    }

    // REST API для админ-панели
    @GetMapping("/admin/orders")
    @ResponseBody
    fun getOrders(
        @RequestParam(required = false) status_id: Long?,
        @RequestParam(required = false) client_login: String?,
        @RequestParam(required = false) date_from: String?,
        @RequestParam(required = false) date_to: String?,
        session: HttpSession
    ): ResponseEntity<Map<String, Any>> {
        val user = session.getAttribute("user") as? Client ?: return ResponseEntity.badRequest().build()
        if (!user.isAdmin) return ResponseEntity.badRequest().build()

        val dateFrom = date_from?.let { 
            if (it.isBlank()) null else {
                try { 
                    if (it.contains("T")) {
                        java.time.LocalDateTime.parse(it)
                    } else {
                        java.time.LocalDate.parse(it).atStartOfDay()
                    }
                } catch (e: Exception) { null }
            }
        }
        val dateTo = date_to?.let { 
            if (it.isBlank()) null else {
                try { 
                    if (it.contains("T")) {
                        java.time.LocalDateTime.parse(it)
                    } else {
                        java.time.LocalDate.parse(it).atTime(23, 59, 59)
                    }
                } catch (e: Exception) { null }
            }
        }
        
        val statusIdFilter = if (status_id != null && status_id > 0) status_id else null
        val clientLoginFilter = if (client_login.isNullOrBlank()) null else client_login.trim()
        
        val orders = adminService.getOrdersWithFilters(statusIdFilter, clientLoginFilter, dateFrom, dateTo)
        val statuses = adminService.getAllOrderStatuses()
        
        println("Загружено заказов: ${orders.size}")
        println("Загружено статусов: ${statuses.size}")
        
        val ordersData: List<Map<String, Any>> = orders.map { order ->
            mapOf<String, Any>(
                "order_id" to (order.orderId ?: 0),
                "login" to (order.client?.login ?: ""),
                "order_date" to (order.orderDate?.toString() ?: ""),
                "total_amount" to order.totalAmount,
                "status_id" to (order.status?.statusId ?: 0),
                "items" to (order.orderItems.map { item ->
                    mapOf<String, Any>(
                        "product_name" to (item.product?.productName ?: ""),
                        "quantity" to item.quantity,
                        "price" to item.price
                    )
                })
            )
        }
        
        val statusesData: List<Map<String, Any>> = statuses.map { status ->
            mapOf<String, Any>(
                "status_id" to (status.statusId ?: 0),
                "status_name" to (status.statusName ?: "")
            )
        }

        return ResponseEntity.ok(mapOf<String, Any>("orders" to ordersData, "statuses" to statusesData))
    }

    @PostMapping("/admin/order/status")
    @ResponseBody
    fun updateOrderStatus(
        @RequestParam order_id: Long,
        @RequestParam status_id: Long,
        session: HttpSession
    ): ResponseEntity<Map<String, Any>> {
        val user = session.getAttribute("user") as? Client ?: return ResponseEntity.badRequest().build()
        if (!user.isAdmin) return ResponseEntity.badRequest().build()

        return try {
            adminService.updateOrderStatus(order_id, status_id)
            ResponseEntity.ok(mapOf("success" to true))
        } catch (e: Exception) {
            ResponseEntity.badRequest().body(mapOf("success" to false, "error" to (e.message ?: "Ошибка")))
        }
    }

    @GetMapping("/admin/products")
    @ResponseBody
    fun getProducts(
        @RequestParam(required = false) category_id: Long?,
        @RequestParam(required = false) type_id: Long?,
        @RequestParam(required = false) producer_id: Long?,
        @RequestParam(required = false) supplier_id: Long?,
        @RequestParam(required = false) min_price: java.math.BigDecimal?,
        @RequestParam(required = false) max_price: java.math.BigDecimal?,
        @RequestParam(required = false) search: String?,
        session: HttpSession
    ): ResponseEntity<List<Map<String, Any>>> {
        val user = session.getAttribute("user") as? Client ?: return ResponseEntity.badRequest().build()
        if (!user.isAdmin) return ResponseEntity.badRequest().build()

        val categoryId = if (category_id != null && category_id > 0) category_id else null
        val typeId = if (type_id != null && type_id > 0) type_id else null
        val producerId = if (producer_id != null && producer_id > 0) producer_id else null
        val supplierId = if (supplier_id != null && supplier_id > 0) supplier_id else null
        val searchQuery = if (search.isNullOrBlank()) null else search.trim()
        
        val products = adminService.getProductsWithFilters(categoryId, typeId, producerId, supplierId, min_price, max_price, searchQuery)
        
        val productsData: List<Map<String, Any>> = products.map { product ->
            mapOf<String, Any>(
                "product_id" to (product.productId ?: 0),
                "product_name" to product.productName,
                "purchase_price" to product.purchasePrice,
                "margin" to product.margin,
                "quantity" to product.quantity,
                "supplier_id" to (product.supplier?.supplierId ?: 0),
                "type_id" to (product.productType?.typeId ?: 0),
                "producer_id" to (product.producer?.producerId ?: 0)
            )
        }

        return ResponseEntity.ok(productsData)
    }

    @GetMapping("/admin/product/meta")
    @ResponseBody
    fun getProductMeta(session: HttpSession): ResponseEntity<Map<String, Any>> {
        val user = session.getAttribute("user") as? Client ?: return ResponseEntity.badRequest().build()
        if (!user.isAdmin) return ResponseEntity.badRequest().build()

        val suppliers: List<Map<String, Any>> = adminService.getAllSuppliers().map { mapOf<String, Any>("id" to (it.supplierId ?: 0), "name" to it.supplierName) }
        val producers: List<Map<String, Any>> = adminService.getAllProducers().map { mapOf<String, Any>("id" to (it.producerId ?: 0), "name" to it.producerName) }
        val categories: List<Map<String, Any>> = adminService.getAllCategories().map { mapOf<String, Any>("id" to (it.categoryId ?: 0), "name" to it.categoryName) }
        val types: List<Map<String, Any>> = adminService.getAllProductTypes().map { 
            mapOf<String, Any>(
                "id" to (it.typeId ?: 0), 
                "name" to it.typeName,
                "category_id" to (it.category?.categoryId ?: 0)
            ) 
        }

        return ResponseEntity.ok(mapOf<String, Any>(
            "suppliers" to suppliers,
            "producers" to producers,
            "categories" to categories,
            "types" to types
        ))
    }

    @PostMapping("/admin/product/add")
    @ResponseBody
    fun addProduct(
        @RequestParam product_name: String,
        @RequestParam purchase_price: BigDecimal,
        @RequestParam margin: BigDecimal,
        @RequestParam quantity: Int,
        @RequestParam supplier_id: Long,
        @RequestParam type_id: Long,
        @RequestParam producer_id: Long,
        session: HttpSession
    ): ResponseEntity<Map<String, Any>> {
        val user = session.getAttribute("user") as? Client ?: return ResponseEntity.badRequest().build()
        if (!user.isAdmin) return ResponseEntity.badRequest().build()

        return try {
            adminService.createOrUpdateProduct(null, product_name, purchase_price, margin, quantity, supplier_id, type_id, producer_id)
            ResponseEntity.ok(mapOf("success" to true))
        } catch (e: Exception) {
            ResponseEntity.badRequest().body(mapOf("success" to false, "error" to (e.message ?: "Ошибка")))
        }
    }

    @PostMapping("/admin/product/update")
    @ResponseBody
    fun updateProduct(
        @RequestParam product_id: Long,
        @RequestParam product_name: String,
        @RequestParam purchase_price: BigDecimal,
        @RequestParam margin: BigDecimal,
        @RequestParam quantity: Int,
        @RequestParam supplier_id: Long,
        @RequestParam type_id: Long,
        @RequestParam producer_id: Long,
        session: HttpSession
    ): ResponseEntity<Map<String, Any>> {
        val user = session.getAttribute("user") as? Client ?: return ResponseEntity.badRequest().build()
        if (!user.isAdmin) return ResponseEntity.badRequest().build()

        return try {
            adminService.createOrUpdateProduct(product_id, product_name, purchase_price, margin, quantity, supplier_id, type_id, producer_id)
            ResponseEntity.ok(mapOf("success" to true))
        } catch (e: Exception) {
            ResponseEntity.badRequest().body(mapOf("success" to false, "error" to (e.message ?: "Ошибка")))
        }
    }

    @PostMapping("/admin/product/delete")
    @ResponseBody
    fun deleteProduct(
        @RequestParam product_id: Long,
        session: HttpSession
    ): ResponseEntity<Map<String, Any>> {
        val user = session.getAttribute("user") as? Client ?: return ResponseEntity.badRequest().build()
        if (!user.isAdmin) return ResponseEntity.badRequest().build()

        val success = adminService.deleteProduct(product_id)
        return if (success) {
            ResponseEntity.ok(mapOf("success" to true, "message" to "Товар удален"))
        } else {
            ResponseEntity.badRequest().body(mapOf("success" to false, "message" to "Товар не найден"))
        }
    }

    @GetMapping("/admin/categories")
    @ResponseBody
    fun getCategories(
        @RequestParam(required = false) search: String?,
        session: HttpSession
    ): ResponseEntity<List<Map<String, Any>>> {
        val user = session.getAttribute("user") as? Client ?: return ResponseEntity.badRequest().build()
        if (!user.isAdmin) return ResponseEntity.badRequest().build()

        val categories = adminService.getCategoriesWithSearch(search)
        return ResponseEntity.ok(categories.map { mapOf<String, Any>("id" to (it.categoryId ?: 0), "name" to it.categoryName) })
    }

    @GetMapping("/admin/types-by-category")
    @ResponseBody
    fun getTypesByCategory(
        @RequestParam category_id: Long,
        @RequestParam(required = false) search: String?,
        session: HttpSession
    ): ResponseEntity<List<Map<String, Any>>> {
        val user = session.getAttribute("user") as? Client ?: return ResponseEntity.badRequest().build()
        if (!user.isAdmin) return ResponseEntity.badRequest().build()

        val types = if (!search.isNullOrBlank()) {
            adminService.getProductTypesByCategoryWithSearch(category_id, search)
        } else {
            adminService.getProductTypesByCategory(category_id)
        }
        return ResponseEntity.ok(types.map { mapOf<String, Any>("id" to (it.typeId ?: 0), "name" to it.typeName) })
    }

    @PostMapping("/admin/categories/add")
    @ResponseBody
    fun addCategory(
        @RequestParam name: String,
        session: HttpSession
    ): ResponseEntity<Map<String, Any>> {
        val user = session.getAttribute("user") as? Client ?: return ResponseEntity.badRequest().build()
        if (!user.isAdmin) return ResponseEntity.badRequest().build()

        return try {
            adminService.createCategory(name)
            ResponseEntity.ok(mapOf("success" to true))
        } catch (e: Exception) {
            ResponseEntity.badRequest().body(mapOf("success" to false, "error" to (e.message ?: "Ошибка")))
        }
    }

    @PostMapping("/admin/categories/update")
    @ResponseBody
    fun updateCategory(
        @RequestParam id: Long,
        @RequestParam name: String,
        session: HttpSession
    ): ResponseEntity<Map<String, Any>> {
        val user = session.getAttribute("user") as? Client ?: return ResponseEntity.badRequest().build()
        if (!user.isAdmin) return ResponseEntity.badRequest().build()

        return try {
            adminService.updateCategory(id, name)
            ResponseEntity.ok(mapOf("success" to true))
        } catch (e: Exception) {
            ResponseEntity.badRequest().body(mapOf("success" to false, "error" to (e.message ?: "Ошибка")))
        }
    }

    @PostMapping("/admin/categories/delete")
    @ResponseBody
    fun deleteCategory(
        @RequestParam id: Long,
        session: HttpSession
    ): ResponseEntity<Map<String, Any>> {
        val user = session.getAttribute("user") as? Client ?: return ResponseEntity.badRequest().build()
        if (!user.isAdmin) return ResponseEntity.badRequest().build()

        val success = adminService.deleteCategory(id)
        return if (success) {
            ResponseEntity.ok(mapOf("success" to true))
        } else {
            ResponseEntity.badRequest().body(mapOf("success" to false))
        }
    }

    @GetMapping("/admin/suppliers")
    @ResponseBody
    fun getSuppliers(
        @RequestParam(required = false) search: String?,
        session: HttpSession
    ): ResponseEntity<List<Map<String, Any>>> {
        val user = session.getAttribute("user") as? Client ?: return ResponseEntity.badRequest().build()
        if (!user.isAdmin) return ResponseEntity.badRequest().build()

        val suppliers = adminService.getSuppliersWithSearch(search)
        return ResponseEntity.ok(suppliers.map { mapOf<String, Any>("id" to (it.supplierId ?: 0), "name" to it.supplierName) })
    }

    @PostMapping("/admin/suppliers/add")
    @ResponseBody
    fun addSupplier(
        @RequestParam name: String,
        session: HttpSession
    ): ResponseEntity<Map<String, Any>> {
        val user = session.getAttribute("user") as? Client ?: return ResponseEntity.badRequest().build()
        if (!user.isAdmin) return ResponseEntity.badRequest().build()

        return try {
            adminService.createSupplier(name, null)
            ResponseEntity.ok(mapOf("success" to true))
        } catch (e: Exception) {
            ResponseEntity.badRequest().body(mapOf("success" to false, "error" to (e.message ?: "Ошибка")))
        }
    }

    @PostMapping("/admin/suppliers/update")
    @ResponseBody
    fun updateSupplier(
        @RequestParam id: Long,
        @RequestParam name: String,
        session: HttpSession
    ): ResponseEntity<Map<String, Any>> {
        val user = session.getAttribute("user") as? Client ?: return ResponseEntity.badRequest().build()
        if (!user.isAdmin) return ResponseEntity.badRequest().build()

        return try {
            adminService.updateSupplier(id, name, null)
            ResponseEntity.ok(mapOf("success" to true))
        } catch (e: Exception) {
            ResponseEntity.badRequest().body(mapOf("success" to false, "error" to (e.message ?: "Ошибка")))
        }
    }

    @PostMapping("/admin/suppliers/delete")
    @ResponseBody
    fun deleteSupplier(
        @RequestParam id: Long,
        session: HttpSession
    ): ResponseEntity<Map<String, Any>> {
        val user = session.getAttribute("user") as? Client ?: return ResponseEntity.badRequest().build()
        if (!user.isAdmin) return ResponseEntity.badRequest().build()

        val success = adminService.deleteSupplier(id)
        return if (success) {
            ResponseEntity.ok(mapOf("success" to true))
        } else {
            ResponseEntity.badRequest().body(mapOf("success" to false))
        }
    }

    @GetMapping("/admin/producers")
    @ResponseBody
    fun getProducers(
        @RequestParam(required = false) search: String?,
        session: HttpSession
    ): ResponseEntity<List<Map<String, Any>>> {
        val user = session.getAttribute("user") as? Client ?: return ResponseEntity.badRequest().build()
        if (!user.isAdmin) return ResponseEntity.badRequest().build()

        val producers = adminService.getProducersWithSearch(search)
        return ResponseEntity.ok(producers.map { mapOf<String, Any>("id" to (it.producerId ?: 0), "name" to it.producerName) })
    }

    @PostMapping("/admin/producers/add")
    @ResponseBody
    fun addProducer(
        @RequestParam name: String,
        session: HttpSession
    ): ResponseEntity<Map<String, Any>> {
        val user = session.getAttribute("user") as? Client ?: return ResponseEntity.badRequest().build()
        if (!user.isAdmin) return ResponseEntity.badRequest().build()

        return try {
            adminService.createProducer(1, name)
            ResponseEntity.ok(mapOf("success" to true))
        } catch (e: Exception) {
            ResponseEntity.badRequest().body(mapOf("success" to false, "error" to (e.message ?: "Ошибка")))
        }
    }

    @PostMapping("/admin/producers/update")
    @ResponseBody
    fun updateProducer(
        @RequestParam id: Long,
        @RequestParam name: String,
        session: HttpSession
    ): ResponseEntity<Map<String, Any>> {
        val user = session.getAttribute("user") as? Client ?: return ResponseEntity.badRequest().build()
        if (!user.isAdmin) return ResponseEntity.badRequest().build()

        return try {
            adminService.updateProducer(id, name)
            ResponseEntity.ok(mapOf("success" to true))
        } catch (e: Exception) {
            ResponseEntity.badRequest().body(mapOf("success" to false, "error" to (e.message ?: "Ошибка")))
        }
    }

    @PostMapping("/admin/producers/delete")
    @ResponseBody
    fun deleteProducer(
        @RequestParam id: Long,
        session: HttpSession
    ): ResponseEntity<Map<String, Any>> {
        val user = session.getAttribute("user") as? Client ?: return ResponseEntity.badRequest().build()
        if (!user.isAdmin) return ResponseEntity.badRequest().build()

        val success = adminService.deleteProducer(id)
        return if (success) {
            ResponseEntity.ok(mapOf("success" to true))
        } else {
            ResponseEntity.badRequest().body(mapOf("success" to false))
        }
    }

    @PostMapping("/admin/types/add")
    @ResponseBody
    fun addType(
        @RequestParam category_id: Long,
        @RequestParam name: String,
        session: HttpSession
    ): ResponseEntity<Map<String, Any>> {
        val user = session.getAttribute("user") as? Client ?: return ResponseEntity.badRequest().build()
        if (!user.isAdmin) return ResponseEntity.badRequest().build()

        return try {
            adminService.createProductType(category_id, name)
            ResponseEntity.ok(mapOf("success" to true))
        } catch (e: Exception) {
            ResponseEntity.badRequest().body(mapOf("success" to false, "error" to (e.message ?: "Ошибка")))
        }
    }

    @PostMapping("/admin/types/update")
    @ResponseBody
    fun updateType(
        @RequestParam id: Long,
        @RequestParam name: String,
        session: HttpSession
    ): ResponseEntity<Map<String, Any>> {
        val user = session.getAttribute("user") as? Client ?: return ResponseEntity.badRequest().build()
        if (!user.isAdmin) return ResponseEntity.badRequest().build()

        return try {
            adminService.updateProductType(id, name)
            ResponseEntity.ok(mapOf("success" to true))
        } catch (e: Exception) {
            ResponseEntity.badRequest().body(mapOf("success" to false, "error" to (e.message ?: "Ошибка")))
        }
    }

    @PostMapping("/admin/types/delete")
    @ResponseBody
    fun deleteType(
        @RequestParam id: Long,
        session: HttpSession
    ): ResponseEntity<Map<String, Any>> {
        val user = session.getAttribute("user") as? Client ?: return ResponseEntity.badRequest().build()
        if (!user.isAdmin) return ResponseEntity.badRequest().build()

        val success = adminService.deleteProductType(id)
        return if (success) {
            ResponseEntity.ok(mapOf("success" to true))
        } else {
            ResponseEntity.badRequest().body(mapOf("success" to false))
        }
    }
}

