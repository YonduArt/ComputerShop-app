package com.example.computer_shop.repository

import com.example.computer_shop.model.Supplier
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface SupplierRepository : JpaRepository<Supplier, Long> {
    @Query("SELECT s FROM Supplier s WHERE :searchPattern IS NULL OR LOWER(s.supplierName) LIKE :searchPattern")
    fun findBySearchQuery(@Param("searchPattern") searchPattern: String?): List<Supplier>
}

