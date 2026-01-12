package com.example.computer_shop.model

import jakarta.persistence.*

@Entity
@Table(name = "product_feature")
@IdClass(ProductFeatureId::class)
class ProductFeature {
    @Id
    @Column(name = "product_id")
    var productId: Long? = null

    @Id
    @Column(name = "feature_id")
    var featureId: Long? = null

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", insertable = false, updatable = false, nullable = false)
    var product: Product? = null

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "feature_id", insertable = false, updatable = false, nullable = false)
    var feature: Feature? = null

    @Column(name = "value", nullable = false)
    var value: String = ""
}

data class ProductFeatureId(
    var productId: Long? = null,
    var featureId: Long? = null
) : java.io.Serializable

