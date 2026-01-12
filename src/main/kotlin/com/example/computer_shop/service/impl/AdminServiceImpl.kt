package com.example.computer_shop.service.impl

import com.example.computer_shop.model.*
import com.example.computer_shop.repository.*
import com.example.computer_shop.service.AdminService
import com.example.computer_shop.service.OrderService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Service
@Transactional
class AdminServiceImpl(
    private val orderRepository: OrderRepository,
    private val orderStatusRepository: OrderStatusRepository,
    private val productRepository: ProductRepository,
    private val supplierRepository: SupplierRepository,
    private val productTypeRepository: ProductTypeRepository,
    private val producerRepository: ProducerRepository,
    private val categoryRepository: CategoryRepository,
    private val countryRepository: CountryRepository,
    private val orderService: OrderService
) : AdminService {
    
    @Transactional(readOnly = true)
    override fun getAllOrders(): List<Order> = orderRepository.findAll()
    
    @Transactional(readOnly = true)
    override fun getOrdersWithFilters(
        statusId: Long?,
        clientLogin: String?,
        dateFrom: java.time.LocalDateTime?,
        dateTo: java.time.LocalDateTime?
    ): List<Order> {
        // Если все фильтры пустые, возвращаем все заказы
        if (statusId == null && clientLogin.isNullOrBlank() && dateFrom == null && dateTo == null) {
            return orderRepository.findAll()
        }
        val clientLoginPattern = if (clientLogin.isNullOrBlank()) null else "%${clientLogin.lowercase()}%"
        return orderRepository.findWithFilters(statusId, clientLoginPattern, dateFrom, dateTo)
    }

    @Transactional(readOnly = true)
    override fun getAllOrderStatuses(): List<OrderStatus> = orderStatusRepository.findAll()

    @Transactional(readOnly = true)
    override fun getAllProducts(): List<Product> = productRepository.findAll()
    
    @Transactional(readOnly = true)
    override fun getProductsWithFilters(
        categoryId: Long?,
        typeId: Long?,
        producerId: Long?,
        supplierId: Long?,
        minPrice: BigDecimal?,
        maxPrice: BigDecimal?,
        searchQuery: String?
    ): List<Product> {
        val searchPattern = if (searchQuery.isNullOrBlank()) null else "%${searchQuery.lowercase()}%"
        return productRepository.findWithFilters(categoryId, typeId, producerId, supplierId, minPrice, maxPrice, searchPattern)
    }

    @Transactional(readOnly = true)
    override fun getAllSuppliers(): List<Supplier> = supplierRepository.findAll()
    
    @Transactional(readOnly = true)
    override fun getSuppliersWithSearch(searchQuery: String?): List<Supplier> {
        val searchPattern = if (searchQuery.isNullOrBlank()) null else "%${searchQuery.lowercase()}%"
        return if (searchPattern == null) supplierRepository.findAll() else supplierRepository.findBySearchQuery(searchPattern)
    }

    @Transactional(readOnly = true)
    override fun getAllCategories(): List<Category> = categoryRepository.findAll()
    
    @Transactional(readOnly = true)
    override fun getCategoriesWithSearch(searchQuery: String?): List<Category> {
        val searchPattern = if (searchQuery.isNullOrBlank()) null else "%${searchQuery.lowercase()}%"
        return if (searchPattern == null) categoryRepository.findAll() else categoryRepository.findBySearchQuery(searchPattern)
    }

    @Transactional(readOnly = true)
    override fun getAllProductTypes(): List<ProductType> = productTypeRepository.findAll()

    @Transactional(readOnly = true)
    override fun getProductTypesByCategory(categoryId: Long): List<ProductType> =
        productTypeRepository.findByCategoryCategoryId(categoryId)
    
    @Transactional(readOnly = true)
    override fun getProductTypesByCategoryWithSearch(categoryId: Long, searchQuery: String?): List<ProductType> {
        val searchPattern = if (searchQuery.isNullOrBlank()) null else "%${searchQuery.lowercase()}%"
        return productTypeRepository.findByCategoryAndSearchQuery(categoryId, searchPattern)
    }

    @Transactional(readOnly = true)
    override fun getAllProducers(): List<Producer> = producerRepository.findAll()
    
    @Transactional(readOnly = true)
    override fun getProducersWithSearch(searchQuery: String?): List<Producer> {
        val searchPattern = if (searchQuery.isNullOrBlank()) null else "%${searchQuery.lowercase()}%"
        return if (searchPattern == null) producerRepository.findAll() else producerRepository.findBySearchQuery(searchPattern)
    }

    override fun updateOrderStatus(orderId: Long, statusId: Long) {
        orderService.updateOrderStatus(orderId, statusId)
    }

    override fun createOrUpdateProduct(
        productId: Long?,
        productName: String,
        purchasePrice: BigDecimal,
        margin: BigDecimal,
        quantity: Int,
        supplierId: Long,
        typeId: Long,
        producerId: Long
    ): Product {
        val supplier = supplierRepository.findById(supplierId).orElseThrow { IllegalArgumentException("Поставщик не найден") }
        val productType = productTypeRepository.findById(typeId).orElseThrow { IllegalArgumentException("Тип не найден") }
        val producer = producerRepository.findById(producerId).orElseThrow { IllegalArgumentException("Производитель не найден") }

        val product = if (productId != null) {
            productRepository.findById(productId).orElseThrow { IllegalArgumentException("Товар не найден") }
        } else {
            Product()
        }

        product.productName = productName
        product.purchasePrice = purchasePrice
        product.margin = margin
        product.quantity = quantity
        product.supplier = supplier
        product.productType = productType
        product.producer = producer

        return productRepository.save(product)
    }

    override fun deleteProduct(productId: Long): Boolean {
        return if (productRepository.existsById(productId)) {
            productRepository.deleteById(productId)
            true
        } else {
            false
        }
    }

    override fun createCategory(name: String): Category {
        val category = Category().apply {
            categoryName = name
        }
        return categoryRepository.save(category)
    }

    override fun updateCategory(categoryId: Long, name: String): Category {
        val category = categoryRepository.findById(categoryId).orElseThrow { IllegalArgumentException("Категория не найдена") }
        category.categoryName = name
        return categoryRepository.save(category)
    }

    override fun deleteCategory(categoryId: Long): Boolean {
        return if (categoryRepository.existsById(categoryId)) {
            categoryRepository.deleteById(categoryId)
            true
        } else {
            false
        }
    }

    override fun createProductType(categoryId: Long, typeName: String): ProductType {
        val category = categoryRepository.findById(categoryId).orElseThrow { IllegalArgumentException("Категория не найдена") }
        val productType = ProductType().apply {
            this.category = category
            this.typeName = typeName
        }
        return productTypeRepository.save(productType)
    }

    override fun updateProductType(typeId: Long, typeName: String): ProductType {
        val productType = productTypeRepository.findById(typeId).orElseThrow { IllegalArgumentException("Тип не найден") }
        productType.typeName = typeName
        return productTypeRepository.save(productType)
    }

    override fun deleteProductType(typeId: Long): Boolean {
        return if (productTypeRepository.existsById(typeId)) {
            productTypeRepository.deleteById(typeId)
            true
        } else {
            false
        }
    }

    override fun createSupplier(name: String, contacts: String?): Supplier {
        val supplier = Supplier().apply {
            supplierName = name
            this.contacts = contacts
        }
        return supplierRepository.save(supplier)
    }

    override fun updateSupplier(supplierId: Long, name: String, contacts: String?): Supplier {
        val supplier = supplierRepository.findById(supplierId).orElseThrow { IllegalArgumentException("Поставщик не найден") }
        supplier.supplierName = name
        supplier.contacts = contacts
        return supplierRepository.save(supplier)
    }

    override fun deleteSupplier(supplierId: Long): Boolean {
        return if (supplierRepository.existsById(supplierId)) {
            supplierRepository.deleteById(supplierId)
            true
        } else {
            false
        }
    }

    override fun createProducer(countryId: Long, name: String): Producer {
        val country = countryRepository.findById(countryId).orElseThrow { IllegalArgumentException("Страна не найдена") }
        val producer = Producer().apply {
            this.country = country
            producerName = name
        }
        return producerRepository.save(producer)
    }

    override fun updateProducer(producerId: Long, name: String): Producer {
        val producer = producerRepository.findById(producerId).orElseThrow { IllegalArgumentException("Производитель не найден") }
        producer.producerName = name
        return producerRepository.save(producer)
    }

    override fun deleteProducer(producerId: Long): Boolean {
        return if (producerRepository.existsById(producerId)) {
            producerRepository.deleteById(producerId)
            true
        } else {
            false
        }
    }
}

