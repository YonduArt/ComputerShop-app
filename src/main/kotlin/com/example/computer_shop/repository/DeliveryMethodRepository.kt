package com.example.computer_shop.repository

import com.example.computer_shop.model.DeliveryMethod
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface DeliveryMethodRepository : JpaRepository<DeliveryMethod, Long>

