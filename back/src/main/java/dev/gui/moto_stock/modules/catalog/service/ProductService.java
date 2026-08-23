package dev.gui.moto_stock.modules.catalog.service;

import dev.gui.moto_stock.modules.catalog.dto.request.ProductRequest;
import dev.gui.moto_stock.modules.catalog.dto.response.ProductResponse;
import dev.gui.moto_stock.modules.catalog.ensurer.ProductEnsurer;
import dev.gui.moto_stock.modules.catalog.entity.Category;
import dev.gui.moto_stock.modules.catalog.entity.Product;
import dev.gui.moto_stock.modules.partner.entity.Supplier;
import dev.gui.moto_stock.modules.catalog.mapper.ProductMapper;
import dev.gui.moto_stock.modules.catalog.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    private final ProductMapper productMapper;

    private final ProductEnsurer productEnsurer;

    // POST
    @Transactional
    public ProductResponse createProduct(ProductRequest productRequest) {
        productEnsurer.ensureSkuNotExists(productRequest.SKU());
        productEnsurer.ensureBarcodeNotExists(productRequest.barcode());

        Category category = productEnsurer.ensureCategoryExists(productRequest.categoryId());
        Supplier supplier = productEnsurer.ensureSupplierExists(productRequest.supplierId());

        Product productToSave = productMapper.toEntity(productRequest, category, supplier);
        productToSave.setIsActive(true);
        Product savedProduct = productRepository.save(productToSave);

        return productMapper.toResponse(savedProduct);
    }

    // GET
    public Page<ProductResponse> listAllProducts(String search, Pageable pageable) {
        return productRepository.findAllBySearch(search.trim(), pageable)
                .map(productMapper::toResponse);
    }

    public ProductResponse listProductById(Long id) {
        Product product = productEnsurer.ensureActiveProductExists(id);
        return productMapper.toResponse(product);
    }

    public Page<ProductResponse> listProductsWithLowStock(Pageable pageable) {
        return productRepository.findProductsWithLowStock(pageable)
                .map(productMapper::toResponse);
    }

    public Page<ProductResponse> listProductsByCategory(Long categoryId, Pageable pageable) {
        productEnsurer.ensureCategoryExists(categoryId);

        return productRepository.findByCategoryIdAndIsActiveTrue(categoryId, pageable)
                .map(productMapper::toResponse);
    }

    public ProductResponse findProductBySku(String sku) {
        Product product = productEnsurer.ensureActiveProductExistsBySku(sku);
        return productMapper.toResponse(product);
    }

    public ProductResponse findProductByBarcode(String barcode) {
        Product product = productEnsurer.ensureActiveProductExistsByBarcode(barcode);
        return productMapper.toResponse(product);
    }


    // UPDATE
    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest productRequest) {
        Product existingProduct = productEnsurer.ensureActiveProductExists(id);

        productEnsurer.ensureStockQuantityWasNotChanged(
                existingProduct.getStockQuantity(),
                productRequest.stockQuantity()
        );

        productEnsurer.ensureSkuAvailableForUpdate(productRequest.SKU(), existingProduct.getSku());
        productEnsurer.ensureBarcodeAvailableForUpdate(productRequest.barcode(), existingProduct.getBarcode());

        Category category = productEnsurer.ensureCategoryExists(productRequest.categoryId());
        Supplier supplier = productEnsurer.ensureSupplierExists(productRequest.supplierId());

        productMapper.updateEntityFromRequest(productRequest, existingProduct, category, supplier);
        Product updatedProduct = productRepository.save(existingProduct);

        return productMapper.toResponse(updatedProduct);
    }

    // DELETE
    @Transactional
    public void deleteProduct(Long id) {
        Product existingProduct = productEnsurer.ensureActiveProductExists(id);

        existingProduct.setIsActive(false);
        productRepository.save(existingProduct);
    }
}
