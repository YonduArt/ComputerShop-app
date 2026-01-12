package com.example.computer_shop.model

import jakarta.persistence.*

@Entity
@Table(name = "country")
class Country {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "country_id")
    var countryId: Long? = null

    @Column(name = "country_name", nullable = false)
    var countryName: String = ""

    @OneToMany(mappedBy = "country", cascade = [CascadeType.ALL], orphanRemoval = true)
    var producers: MutableList<Producer> = mutableListOf()
}

