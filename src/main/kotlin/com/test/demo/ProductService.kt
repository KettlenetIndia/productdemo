package com.test.demo


import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import  org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.RowMapper
import java.util.*


@Service
class ProductService(private val db: JdbcTemplate)
{
    private val rowMapper = RowMapper<ProductModel> { rs, _ ->
        ProductModel(
            id = rs.getLong("id"),
            title = rs.getString("title"),
            vendor = rs.getString("vendor"),variants = mutableListOf()
        )
    }

    fun getAllProducts(): List<ProductModel> {
        val sql = """
        SELECT p.id as product_id, p.title as product_title, p.vendor,
               v.id as variant_id, v.title as variant_title, v.price, v.featured_image
        FROM products p
        LEFT JOIN variants v ON v.product_id = p.id
        ORDER BY p.id desc
    """.trimIndent()

        val rows = db.queryForList(sql)

        val products = mutableMapOf<Long, ProductModel>()
        val objectMapper = ObjectMapper()
        for (row in rows) {
            val productId = (row["product_id"] as Int).toLong()
            val product = products.getOrPut(productId) {
                ProductModel(
                    id = productId,
                    title = row["product_title"] as String,
                    vendor = row["vendor"] as String,
                    variants = mutableListOf()
                )
            }
            if (row["variant_id"] != null) {
                val featured_image =  row["featured_image"].toString()
                var map : Map<String, Any>? = null
                if (featured_image != "null")
                {
                     map = objectMapper.readValue(featured_image, Map::class.java) as Map<String, Any>
                }
                val variant = VariantModel(
                    id = (row["variant_id"] as Int).toLong(),
                    title = row["variant_title"] as String,
                    price = (row["price"] ?: "0.0").toString(),
                    featured_image = map?.let {
                        FeaturedImageModel(
                            src = it["src"] as? String
                        )
                    }
                )
                (product.variants as MutableList).add(variant)
            }

        }

        return products.values.toList()
    }

    fun addProductWithVariant(title: String, vendor: String, variantTitle: String, price: Double, imageBase64: String?) {
        val mapper = ObjectMapper()
        val productId = db.queryForObject(
            "INSERT INTO products (title, vendor) VALUES (?, ?) RETURNING id",
            Int::class.java, title, vendor
        )!!

        val featuredImageJson = if (!imageBase64.isNullOrBlank()) {
            val dataUri = "data:image/png;base64,$imageBase64"  // assumes PNG
            val json = mapOf("src" to dataUri)
            mapper.writeValueAsString(json)
        } else null

        db.update(
            "INSERT INTO variants (product_id, title, price, featured_image) VALUES (?, ?, ?, CAST(? AS JSONB))",
            productId, variantTitle, price, featuredImageJson
        )
    }


    fun saveProducts(products: List<ProductModel>) {
        val currentCount = db.queryForObject("SELECT COUNT(*) FROM products", Int::class.java) ?: 0
        if (currentCount >= 50) {
            println("⚠️ Already have $currentCount products, skipping insert")
            return
        }

        val remaining = 50 - currentCount
        val toInsert = products.take(remaining)
        val mapper = ObjectMapper()

        toInsert.forEach { product ->

            val productId = db.queryForList(
                "INSERT INTO products (title, vendor) VALUES (?, ?) returning id",
                product.title, product.vendor
            ).first()["id"] as Int

            product.variants?.forEach { variant ->
                val price = variant.price.toDoubleOrNull() ?: 0.0
                val jsonb = mapper.writeValueAsString(variant.featured_image)
                db.update("INSERT INTO variants (title, price, featured_image, product_id) VALUES (?, ?, ?::jsonb, ?)", variant.title, price, jsonb, productId)
            }
        }

        println("✅ Inserted ${toInsert.size} products (total capped at 50).")
    }



}