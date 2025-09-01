package com.test.demo

import org.springframework.core.ParameterizedTypeReference
import org.springframework.http.HttpMethod
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.web.client.RestTemplate

@Component
class ProductJob(private val productService: ProductService) {
    private val restTemplate = RestTemplate()
    @Scheduled(initialDelay = 0, fixedRate = 86_400_000)
    fun fetchProducts()
    {
        val response = restTemplate.getForObject(
            "https://famme.no/products.json",
            ProductResponse::class.java
        )
        val products: List<ProductModel> = response?.products ?: emptyList()
        productService.saveProducts(products)
    }
}