package dev.gui.moto_stock.modules.inventory.mapper;

import dev.gui.moto_stock.modules.catalog.entity.Product;
import dev.gui.moto_stock.modules.inventory.dto.request.StockMovementRequest;
import dev.gui.moto_stock.modules.inventory.dto.response.StockMovementResponse;
import dev.gui.moto_stock.modules.inventory.entity.StockMovement;
import org.springframework.stereotype.Component;

@Component
public class StockMovementMapper {


    public StockMovement toEntity(StockMovementRequest request, Product product) {
        if (request == null || product == null) {
            return null;
        }

        return StockMovement.builder()
                .product(product)
                .movementType(request.movementType())
                .quantity(request.quantity())
                .observation(request.observation())
                .userId(request.userId())
                .build();
    }

    public StockMovementResponse toResponse(StockMovement stockMovement) {
        if (stockMovement == null) {
            return null;
        }

        return new StockMovementResponse(
                stockMovement.getId(),
                stockMovement.getProduct().getId(),
                stockMovement.getProduct().getName(),
                stockMovement.getMovementType(),
                stockMovement.getQuantity(),
                stockMovement.getObservation(),
                stockMovement.getUserId(),
                stockMovement.getCreatedAt(),
                stockMovement.getUpdatedAt()
        );
    }
}