package com.example.computer_shop.service

import com.example.computer_shop.dto.*
import com.example.computer_shop.model.Product
import java.math.BigDecimal

interface ProductService {
    fun findAllCategories(): List<CategoryDto>
    fun findAllTypes(): List<ProductTypeDto>
    fun findTypesByCategory(categoryId: Long): List<ProductTypeDto>
    fun findAllProducers(): List<ProducerDto>
    fun findProductsWithFilters(
        categoryId: Long?,
        typeId: Long?,
        producerId: Long?,
        supplierId: Long?,
        minPrice: BigDecimal?,
        maxPrice: BigDecimal?,
        searchQuery: String?
    ): List<ProductDto>
    fun findProductFeatures(productId: Long): List<ProductFeatureDto>
    fun findById(productId: Long): Product?
}
