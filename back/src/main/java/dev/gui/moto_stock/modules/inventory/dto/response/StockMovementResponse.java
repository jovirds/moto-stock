package dev.gui.moto_stock.modules.inventory.dto.response;

import dev.gui.moto_stock.modules.inventory.entity.enums.MovementType;
import java.time.LocalDateTime;

public record StockMovementResponse(
        Long id,
        Long productId,
        String productName,
        MovementType movementType,
        Integer quantity,
        String observation,
        Long userId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}