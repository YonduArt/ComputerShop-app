package com.example.computer_shop.repository

import com.example.computer_shop.model.Producer
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface ProducerRepository : JpaRepository<Producer, Long> {
    @Query("SELECT p FROM Producer p WHERE :searchPattern IS NULL OR LOWER(p.producerName) LIKE :searchPattern")
    fun findBySearchQuery(@Param("searchPattern") searchPattern: String?): List<Producer>
}

