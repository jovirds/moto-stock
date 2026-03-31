package dev.gui.moto_stock.modules.sales.repository;

import dev.gui.moto_stock.modules.sales.entity.SaleItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SaleItemRepository extends JpaRepository<SaleItem, Long> {

    List<SaleItem> findByProductId(Long productId);

}