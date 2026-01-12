package com.example.computer_shop.repository

import com.example.computer_shop.model.Feature
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface FeatureRepository : JpaRepository<Feature, Long>

