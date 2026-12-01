package dev.gui.moto_stock.modules.catalog.service;

import dev.gui.moto_stock.core.config.PaginationConfig;
import dev.gui.moto_stock.core.exception.BusinessRuleException;
import dev.gui.moto_stock.modules.catalog.dto.request.ProductRequest;
import dev.gui.moto_stock.modules.catalog.dto.response.ProductPageResponse;
import dev.gui.moto_stock.modules.catalog.dto.response.ProductResponse;
import dev.gui.moto_stock.modules.catalog.ensurer.ProductEnsurer;
import dev.gui.moto_stock.modules.catalog.entity.Category;
import dev.gui.moto_stock.modules.catalog.entity.Product;
import dev.gui.moto_stock.modules.partner.entity.Supplier;
import dev.gui.moto_stock.modules.catalog.mapper.ProductMapper;
import dev.gui.moto_stock.modules.catalog.repository.ProductRepository;
import dev.gui.moto_stock.modules.catalog.repository.ProductSearchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    private final ProductSearchRepository productSearchRepository;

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
    @Transactional(readOnly = true)
    public ProductPageResponse searchProducts(String q, int page, int size) {
        if (q == null || q.isBlank()) {
            throw new BusinessRuleException("O termo de busca não pode estar em branco.");
        }
        if (page < 0) {
            throw new BusinessRuleException("O número da página não pode ser negativo.");
        }
        if (size < 1 || size > PaginationConfig.MAX_PAGE_SIZE) {
            throw new BusinessRuleException("O tamanho da página deve estar entre 1 e " + PaginationConfig.MAX_PAGE_SIZE + ".");
        }

        int offset = page * size + 1;
        int limit = size;
        String escapedTerm = escapeLike(q.trim());

        List<ProductResponse> content = productSearchRepository.searchActiveProducts(escapedTerm, offset, limit)
                .stream()
                .map(productMapper::toResponse)
                .toList();

        long totalElements = productSearchRepository.countActiveProducts(escapedTerm);
        int totalPages = totalElements == 0 ? 0 : (int) ((totalElements + size - 1) / size);

        return new ProductPageResponse(content, page, size, totalElements, totalPages);
    }

    private String escapeLike(String term) {
        return term
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }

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
