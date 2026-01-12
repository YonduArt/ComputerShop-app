package com.example.computer_shop.service

import com.example.computer_shop.model.*
import java.math.BigDecimal

interface AdminService {
    fun getAllOrders(): List<Order>
    fun getOrdersWithFilters(
        statusId: Long?,
        clientLogin: String?,
        dateFrom: java.time.LocalDateTime?,
        dateTo: java.time.LocalDateTime?
    ): List<Order>
    fun getAllOrderStatuses(): List<OrderStatus>
    fun getAllProducts(): List<Product>
    fun getProductsWithFilters(
        categoryId: Long?,
        typeId: Long?,
        producerId: Long?,
        supplierId: Long?,
        minPrice: BigDecimal?,
        maxPrice: BigDecimal?,
        searchQuery: String?
    ): List<Product>
    fun getAllSuppliers(): List<Supplier>
    fun getSuppliersWithSearch(searchQuery: String?): List<Supplier>
    fun getAllCategories(): List<Category>
    fun getCategoriesWithSearch(searchQuery: String?): List<Category>
    fun getAllProductTypes(): List<ProductType>
    fun getProductTypesByCategory(categoryId: Long): List<ProductType>
    fun getProductTypesByCategoryWithSearch(categoryId: Long, searchQuery: String?): List<ProductType>
    fun getAllProducers(): List<Producer>
    fun getProducersWithSearch(searchQuery: String?): List<Producer>
    fun updateOrderStatus(orderId: Long, statusId: Long)
    fun createOrUpdateProduct(
        productId: Long?,
        productName: String,
        purchasePrice: BigDecimal,
        margin: BigDecimal,
        quantity: Int,
        supplierId: Long,
        typeId: Long,
        producerId: Long
    ): Product
    fun deleteProduct(productId: Long): Boolean
    fun createCategory(name: String): Category
    fun updateCategory(categoryId: Long, name: String): Category
    fun deleteCategory(categoryId: Long): Boolean
    fun createProductType(categoryId: Long, typeName: String): ProductType
    fun updateProductType(typeId: Long, typeName: String): ProductType
    fun deleteProductType(typeId: Long): Boolean
    fun createSupplier(name: String, contacts: String?): Supplier
    fun updateSupplier(supplierId: Long, name: String, contacts: String?): Supplier
    fun deleteSupplier(supplierId: Long): Boolean
    fun createProducer(countryId: Long, name: String): Producer
    fun updateProducer(producerId: Long, name: String): Producer
    fun deleteProducer(producerId: Long): Boolean
}
