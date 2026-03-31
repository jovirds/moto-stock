package dev.gui.moto_stock.modules.inventory.repository;

import dev.gui.moto_stock.modules.inventory.entity.StockMovement;
import dev.gui.moto_stock.modules.inventory.entity.enums.MovementType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {


    List<StockMovement> findByProductId(Long productId);

    List<StockMovement> findByUserId(Long userId);

    List<StockMovement> findByMovementType(MovementType movementType);

}