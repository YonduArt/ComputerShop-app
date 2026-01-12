package com.example.computer_shop.model

import jakarta.persistence.*

@Entity
@Table(name = "supplier")
class Supplier {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "supplier_id")
    var supplierId: Long? = null

    @Column(name = "supplier_name", nullable = false)
    var supplierName: String = ""

    @Column(name = "contacts")
    var contacts: String? = null

    @OneToMany(mappedBy = "supplier", cascade = [CascadeType.ALL], orphanRemoval = true)
    var products: MutableList<Product> = mutableListOf()
}

