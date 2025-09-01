package com.test.demo

data class ProductResponse(
    val products: List<ProductModel>
)

data class ProductModel(
    val id: Long,
    val title: String,
    val vendor: String,
    val variants: List<VariantModel>?
)

data class VariantModel(
    val id: Long,
    val title: String,
    val price: String,
    val featured_image: FeaturedImageModel? // store JSON as a map
)

data class FeaturedImageModel(
    val src: String?
)