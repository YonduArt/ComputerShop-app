package com.example.computer_shop.model

import jakarta.persistence.*
import java.math.BigDecimal

@Entity
@Table(name = "product")
class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    var productId: Long? = null

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    var supplier: Supplier? = null

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "type_id", nullable = false)
    var productType: ProductType? = null

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producer_id", nullable = false)
    var producer: Producer? = null

    @Column(name = "product_name", nullable = false)
    var productName: String = ""

    @Column(name = "purchase_price", nullable = false, precision = 10, scale = 2)
    var purchasePrice: BigDecimal = BigDecimal.ZERO

    @Column(name = "margin", nullable = false, precision = 10, scale = 2)
    var margin: BigDecimal = BigDecimal.ZERO

    @Column(name = "quantity", nullable = false)
    var quantity: Int = 0

    @OneToMany(mappedBy = "product", cascade = [CascadeType.ALL], orphanRemoval = true)
    var productFeatures: MutableList<ProductFeature> = mutableListOf()

    @OneToMany(mappedBy = "product", cascade = [CascadeType.ALL], orphanRemoval = true)
    var orderItems: MutableList<OrderItem> = mutableListOf()

    fun getPrice(): BigDecimal = purchasePrice + margin
}

