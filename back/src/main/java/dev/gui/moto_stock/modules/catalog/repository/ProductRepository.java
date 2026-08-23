package dev.gui.moto_stock.modules.catalog.repository;

import dev.gui.moto_stock.modules.catalog.entity.Product;
import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySku(String sku);

    Optional<Product> findBySkuAndIsActiveTrue(String sku);

    default Product getBySku(String sku) {
        return findBySku(sku)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado com SKU: " + sku));
    }

    Optional<Product> findByBarcode(String barcode);

    Optional<Product> findByBarcodeAndIsActiveTrue(String barcode);

    Optional<Product> findByIdAndIsActiveTrue(Long id);

        @Query("""
            SELECT p FROM Product p
            WHERE p.isActive = true
              AND (:search = '' OR
               lower(p.name) LIKE lower(concat('%', :search, '%')) OR
               lower(p.sku) LIKE lower(concat('%', :search, '%')) OR
               lower(p.brand) LIKE lower(concat('%', :search, '%')) OR
               lower(p.barcode) LIKE lower(concat('%', :search, '%')))
            """)
        Page<Product> findAllBySearch(@Param("search") String search, Pageable pageable);

    Page<Product> findByCategoryIdAndIsActiveTrue(Long categoryId, Pageable pageable);

    Page<Product> findBySupplierIdAndIsActiveTrue(Long supplierId, Pageable pageable);

    boolean existsByCategoryId(Long categoryId);

    boolean existsBySupplierId(Long supplierId);

    Page<Product> findByBrandIgnoreCase(String brand, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.stockQuantity <= p.minStock AND p.isActive = true")
    Page<Product> findProductsWithLowStock(Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.id = :id")
    Optional<Product> findByIdForUpdate(Long id);
}