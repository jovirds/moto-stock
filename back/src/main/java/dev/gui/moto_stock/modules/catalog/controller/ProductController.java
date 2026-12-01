package dev.gui.moto_stock.modules.catalog.controller;

import dev.gui.moto_stock.core.security.CustomUserDetails;
import dev.gui.moto_stock.modules.catalog.dto.request.ProductRequest;
import dev.gui.moto_stock.modules.catalog.dto.response.ProductFavoriteResponse;
import dev.gui.moto_stock.modules.catalog.dto.response.ProductResponse;
import dev.gui.moto_stock.modules.catalog.service.ProductFavoriteService;
import dev.gui.moto_stock.modules.catalog.service.ProductService;
import dev.gui.moto_stock.core.config.PaginationConfig;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    private final ProductFavoriteService productFavoriteService;

    // POST
    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@RequestBody @Valid ProductRequest productRequest) {
        ProductResponse createdProduct = productService.createProduct(productRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProduct);
    }

    // GET
    @GetMapping
    public ResponseEntity<Page<ProductResponse>> listAllProducts(
            @RequestParam(defaultValue = "") String search,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(productService.listAllProducts(search, PaginationConfig.normalize(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> listProductById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(productService.listProductById(id));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<Page<ProductResponse>> listProductsWithLowStock(
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(productService.listProductsWithLowStock(pageable));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<Page<ProductResponse>> listProductsByCategory(
            @PathVariable("categoryId") Long categoryId,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(productService.listProductsByCategory(categoryId, pageable));
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable("id") Long id,
            @RequestBody @Valid ProductRequest productRequest) {
        return ResponseEntity.ok(productService.updateProduct(id, productRequest));
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable("id") Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/favorite")
    public ResponseEntity<ProductFavoriteResponse> addFavorite(
            @PathVariable("id") Long id,
            Authentication authentication) {
        ProductFavoriteResponse response = productFavoriteService.addFavorite(id, getAuthenticatedUserId(authentication));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{id}/favorite")
    public ResponseEntity<Void> removeFavorite(
            @PathVariable("id") Long id,
            Authentication authentication) {
        productFavoriteService.removeFavorite(id, getAuthenticatedUserId(authentication));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/favorites")
    public ResponseEntity<List<ProductFavoriteResponse>> listFavorites(Authentication authentication) {
        return ResponseEntity.ok(productFavoriteService.listFavorites(getAuthenticatedUserId(authentication)));
    }

    private Long getAuthenticatedUserId(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
            return userDetails.getUser().getId();
        }
        throw new IllegalStateException("Usuário autenticado não encontrado.");
    }
}