package com.test.demo


import com.test.demo.ProductService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import java.util.Base64



@Controller
@RequestMapping("/products")
class ProductsController(private val productService: ProductService)
{
    @GetMapping("/")
    fun  index() = "products"

    @GetMapping("/allproducts")
    @ResponseBody
     fun getProducts() : List<ProductModel>
    {
        return productService.getAllProducts()
    }
    @GetMapping
    fun showProductsPage(): String = "products"
//
    @GetMapping("/list")
    fun listProducts(model: Model): String {
        model.addAttribute("products", productService.getAllProducts())
        return "fragments/product-table :: productTable"
    }

    @PostMapping("/add")
    fun addProduct(
        @RequestParam title: String,
        @RequestParam vendor: String,
        @RequestParam variantTitle: String,
        @RequestParam price: Double,
        @RequestParam(required = false) imageFile: MultipartFile?,
        model: Model
    ): String {
        val imageBase64 = imageFile?.bytes?.let { Base64.getEncoder().encodeToString(it) }
        productService.addProductWithVariant(title, vendor, variantTitle, price, imageBase64)
        model.addAttribute("products", productService.getAllProducts())
        return "fragments/product-table :: productTable"
    }

//
//    @GetMapping("/add")
//    fun showAddProductPage(model: Model): String {
//        return "add-product"
//    }
//



}


