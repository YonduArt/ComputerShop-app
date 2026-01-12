package com.example.computer_shop.repository

import com.example.computer_shop.model.ProductFeature
import com.example.computer_shop.model.ProductFeatureId
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface ProductFeatureRepository : JpaRepository<ProductFeature, ProductFeatureId> {
    fun findByProductId(productId: Long): List<ProductFeature>
}

