package com.example.computer_shop.repository

import com.example.computer_shop.model.Order
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface OrderRepository : JpaRepository<Order, Long> {
    @Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.orderItems items LEFT JOIN FETCH items.product WHERE o.client.clientId = :clientId ORDER BY o.orderDate DESC")
    fun findByClientClientId(@Param("clientId") clientId: Long): List<Order>
    
    @Query("""
        SELECT DISTINCT o FROM Order o 
        LEFT JOIN FETCH o.orderItems items 
        LEFT JOIN FETCH items.product 
        LEFT JOIN FETCH o.client
        LEFT JOIN FETCH o.status
        WHERE (:statusId IS NULL OR o.status.statusId = :statusId)
        AND (:clientLoginPattern IS NULL OR LOWER(o.client.login) LIKE :clientLoginPattern)
        AND (:dateFrom IS NULL OR o.orderDate >= :dateFrom)
        AND (:dateTo IS NULL OR o.orderDate <= :dateTo)
        ORDER BY o.orderDate DESC
    """)
    fun findWithFilters(
        @Param("statusId") statusId: Long?,
        @Param("clientLoginPattern") clientLoginPattern: String?,
        @Param("dateFrom") dateFrom: java.time.LocalDateTime?,
        @Param("dateTo") dateTo: java.time.LocalDateTime?
    ): List<Order>
    
    @Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.orderItems items LEFT JOIN FETCH items.product LEFT JOIN FETCH o.client LEFT JOIN FETCH o.status ORDER BY o.orderDate DESC")
    override fun findAll(): List<Order>
}

