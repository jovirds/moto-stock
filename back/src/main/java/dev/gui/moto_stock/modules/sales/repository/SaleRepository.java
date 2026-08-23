package dev.gui.moto_stock.modules.sales.repository;

import dev.gui.moto_stock.modules.sales.entity.Sale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SaleRepository extends JpaRepository<Sale, Long> {

    Page<Sale> findByCustomerId(Long customerId, Pageable pageable);

    Page<Sale> findByUserId(Long userId, Pageable pageable);

    boolean existsByCustomerId(Long customerId);

}
