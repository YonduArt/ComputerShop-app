package com.example.computer_shop.repository

import com.example.computer_shop.model.ProductType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface ProductTypeRepository : JpaRepository<ProductType, Long> {
    fun findByCategoryCategoryId(categoryId: Long): List<ProductType>
    
    @Query("SELECT pt FROM ProductType pt WHERE pt.category.categoryId = :categoryId AND (:searchPattern IS NULL OR LOWER(pt.typeName) LIKE :searchPattern)")
    fun findByCategoryAndSearchQuery(@Param("categoryId") categoryId: Long, @Param("searchPattern") searchPattern: String?): List<ProductType>
}

