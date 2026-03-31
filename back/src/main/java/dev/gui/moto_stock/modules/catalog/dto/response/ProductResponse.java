package dev.gui.moto_stock.modules.catalog.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponse(
        Long id,
        String name,
        String description,
        String brand,
        String compatibleModel,
        String barcode,
        String SKU,
        BigDecimal costPrice,
        BigDecimal salePrice,
        Integer stockQuantity,
        Integer minStock,
        Boolean isActive,
        Long categoryId,
        Long supplierId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
