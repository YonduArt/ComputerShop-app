package com.example.computer_shop.repository

import com.example.computer_shop.model.Product
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.math.BigDecimal

@Repository
interface ProductRepository : JpaRepository<Product, Long> {
    @Query("""
        SELECT p FROM Product p 
        WHERE (:categoryId IS NULL OR p.productType.category.categoryId = :categoryId)
        AND (:typeId IS NULL OR p.productType.typeId = :typeId)
        AND (:producerId IS NULL OR p.producer.producerId = :producerId)
        AND (:supplierId IS NULL OR p.supplier.supplierId = :supplierId)
        AND (:minPrice IS NULL OR (p.purchasePrice + p.margin) >= :minPrice)
        AND (:maxPrice IS NULL OR (p.purchasePrice + p.margin) <= :maxPrice)
        AND (:searchPattern IS NULL OR LOWER(p.productName) LIKE :searchPattern)
    """)
    fun findWithFilters(
        @Param("categoryId") categoryId: Long?,
        @Param("typeId") typeId: Long?,
        @Param("producerId") producerId: Long?,
        @Param("supplierId") supplierId: Long?,
        @Param("minPrice") minPrice: BigDecimal?,
        @Param("maxPrice") maxPrice: BigDecimal?,
        @Param("searchPattern") searchPattern: String?
    ): List<Product>
}

