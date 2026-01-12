package com.example.computer_shop.model

import jakarta.persistence.*

@Entity
@Table(name = "producer")
class Producer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "producer_id")
    var producerId: Long? = null

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "country_id", nullable = false)
    var country: Country? = null

    @Column(name = "producer_name", nullable = false)
    var producerName: String = ""

    @OneToMany(mappedBy = "producer", cascade = [CascadeType.ALL], orphanRemoval = true)
    var products: MutableList<Product> = mutableListOf()
}

