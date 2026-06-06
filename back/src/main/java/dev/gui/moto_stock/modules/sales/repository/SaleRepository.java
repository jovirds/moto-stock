package dev.gui.moto_stock.modules.sales.repository;

import dev.gui.moto_stock.modules.sales.entity.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SaleRepository extends JpaRepository<Sale, Long> {

    List<Sale> findByCustomerId(Long customerId);

    List<Sale> findByUserId(Long userId);

    boolean existsByCustomerId(Long customerId);

}
