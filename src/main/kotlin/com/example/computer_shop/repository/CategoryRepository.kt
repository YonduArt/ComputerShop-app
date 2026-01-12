package com.example.computer_shop.repository

import com.example.computer_shop.model.Category
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface CategoryRepository : JpaRepository<Category, Long> {
    @Query("SELECT c FROM Category c WHERE :searchPattern IS NULL OR LOWER(c.categoryName) LIKE :searchPattern")
    fun findBySearchQuery(@Param("searchPattern") searchPattern: String?): List<Category>
}

