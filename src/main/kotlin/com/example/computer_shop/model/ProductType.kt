package com.example.computer_shop.model

import jakarta.persistence.*

@Entity
@Table(name = "product_type")
class ProductType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "type_id")
    var typeId: Long? = null

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    var category: Category? = null

    @Column(name = "type_name", nullable = false)
    var typeName: String = ""

    @ManyToMany
    @JoinTable(
        name = "type_feature",
        joinColumns = [JoinColumn(name = "type_id")],
        inverseJoinColumns = [JoinColumn(name = "feature_id")]
    )
    var features: MutableSet<Feature> = mutableSetOf()

    @OneToMany(mappedBy = "productType", cascade = [CascadeType.ALL], orphanRemoval = true)
    var products: MutableList<Product> = mutableListOf()
}

