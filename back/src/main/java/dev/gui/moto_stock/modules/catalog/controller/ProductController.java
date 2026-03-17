package dev.gui.moto_stock.modules.catalog.controller;

import dev.gui.moto_stock.modules.catalog.dto.request.CategoryRequest;
import dev.gui.moto_stock.modules.catalog.dto.request.ProductRequest;
import dev.gui.moto_stock.modules.catalog.dto.response.ProductResponse;
import dev.gui.moto_stock.modules.catalog.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    // POST
    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@RequestBody @Valid ProductRequest productRequest, CategoryRequest categoryRequest) {
        ProductResponse createdProduct = productService.createProduct(productRequest, categoryRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProduct);
    }

    // GET
    @GetMapping
    public ResponseEntity<List<ProductResponse>> listAllProducts() {
        List<ProductResponse> productList = productService.listAllProducts();
        return ResponseEntity.ok(productList);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> listProductById(@PathVariable("id") Long id) {
        ProductResponse productById = productService.listProductById(id);
        return ResponseEntity.ok(productById);
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<ProductResponse>> listProductsWithLowStock() {
        List<ProductResponse> productsWithLowStock = productService.listProductsWithLowStock();
        return ResponseEntity.ok(productsWithLowStock);
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<ProductResponse>> listProductsByCategory(
            @PathVariable("categoryId") Long categoryId) {
        List<ProductResponse> productsByCategory = productService.listProductsByCategory(categoryId);
        return ResponseEntity.ok(productsByCategory);
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable("id") Long id,
            @RequestBody @Valid ProductRequest productRequest) {
        ProductResponse updatedProduct = productService.updateProduct(id, productRequest);
        return ResponseEntity.ok(updatedProduct);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable("id") Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}