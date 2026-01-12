package com.example.computer_shop.dto

import java.math.BigDecimal

data class ProductDto(
    val productId: Long,
    val productName: String,
    val typeName: String?,
    val producerName: String?,
    val purchasePrice: BigDecimal,
    val margin: BigDecimal,
    val quantity: Int,
    val features: List<ProductFeatureDto> = emptyList()
) {
    val price: BigDecimal
        get() = purchasePrice + margin
}

data class ProductFeatureDto(
    val featureName: String,
    val value: String
)

