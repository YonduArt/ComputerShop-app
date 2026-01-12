package com.example.computer_shop.service.impl

import com.example.computer_shop.dto.*
import com.example.computer_shop.model.Product
import com.example.computer_shop.repository.*
import com.example.computer_shop.service.ProductService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Service
@Transactional(readOnly = true)
class ProductServiceImpl(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository,
    private val productTypeRepository: ProductTypeRepository,
    private val producerRepository: ProducerRepository,
    private val supplierRepository: SupplierRepository,
    private val productFeatureRepository: ProductFeatureRepository
) : ProductService {
    
    override fun findAllCategories(): List<CategoryDto> {
        return categoryRepository.findAll().map { 
            CategoryDto(it.categoryId!!, it.categoryName) 
        }
    }

    override fun findAllTypes(): List<ProductTypeDto> {
        return productTypeRepository.findAll().map {
            ProductTypeDto(
                it.typeId!!,
                it.typeName,
                it.category?.categoryId
            )
        }
    }

    override fun findTypesByCategory(categoryId: Long): List<ProductTypeDto> {
        return productTypeRepository.findByCategoryCategoryId(categoryId).map {
            ProductTypeDto(
                it.typeId!!,
                it.typeName,
                it.category?.categoryId
            )
        }
    }

    override fun findAllProducers(): List<ProducerDto> {
        return producerRepository.findAll().map {
            ProducerDto(
                it.producerId!!,
                it.producerName
            )
        }
    }

    override fun findProductsWithFilters(
        categoryId: Long?,
        typeId: Long?,
        producerId: Long?,
        supplierId: Long?,
        minPrice: BigDecimal?,
        maxPrice: BigDecimal?,
        searchQuery: String?
    ): List<ProductDto> {
        val searchPattern = if (searchQuery.isNullOrBlank()) null else "%${searchQuery.lowercase()}%"
        val products = productRepository.findWithFilters(categoryId, typeId, producerId, supplierId, minPrice, maxPrice, searchPattern)
        return products.map { product ->
            val features = product.productFeatures.map { pf ->
                ProductFeatureDto(
                    pf.feature?.featureName ?: "",
                    pf.value
                )
            }
            ProductDto(
                productId = product.productId!!,
                productName = product.productName,
                typeName = product.productType?.typeName,
                producerName = product.producer?.producerName,
                purchasePrice = product.purchasePrice,
                margin = product.margin,
                quantity = product.quantity,
                features = features
            )
        }
    }

    override fun findProductFeatures(productId: Long): List<ProductFeatureDto> {
        return productFeatureRepository.findByProductId(productId).map {
            ProductFeatureDto(
                it.feature?.featureName ?: "",
                it.value
            )
        }
    }

    override fun findById(productId: Long): Product? = productRepository.findById(productId).orElse(null)
}

