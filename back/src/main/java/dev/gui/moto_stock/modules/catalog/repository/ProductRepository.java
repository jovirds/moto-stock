package dev.gui.moto_stock.modules.catalog.repository;

import dev.gui.moto_stock.modules.catalog.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySKU(String sku);

    default Product getBySKU(String sku){
        return findBySKU(sku).orElseThrow(() -> new RuntimeException());
    }

    Optional<Product> findByBarcode(String barcode);

    Page<Product> findAllByIsActiveTrue(Pageable pageable);

    List<Product> findByCategoryId(Long categoryId);

    List<Product> findBySupplierId(Long supplierId);

    List<Product> findByBrandIgnoreCase(String brand);

    @Query("SELECT p FROM Product p WHERE p.stockQuantity <= p.minStock AND p.isActive = true")
    List<Product> findProductsWithLowStock();
}
