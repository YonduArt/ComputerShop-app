package com.example.computer_shop.model

import jakarta.persistence.*

@Entity
@Table(name = "category")
class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    var categoryId: Long? = null

    @Column(name = "category_name", nullable = false)
    var categoryName: String = ""

    @OneToMany(mappedBy = "category", cascade = [CascadeType.ALL], orphanRemoval = true)
    var productTypes: MutableList<ProductType> = mutableListOf()
}

