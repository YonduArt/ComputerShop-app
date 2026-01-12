package com.example.computer_shop.model

import jakarta.persistence.*

@Entity
@Table(name = "feature")
class Feature {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "feature_id")
    var featureId: Long? = null

    @Column(name = "feature_name", nullable = false)
    var featureName: String = ""

    @ManyToMany(mappedBy = "features")
    var productTypes: MutableSet<ProductType> = mutableSetOf()

    @OneToMany(mappedBy = "feature", cascade = [CascadeType.ALL], orphanRemoval = true)
    var productFeatures: MutableList<ProductFeature> = mutableListOf()
}

