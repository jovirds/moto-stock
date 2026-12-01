package dev.gui.moto_stock.modules.catalog.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductFavoriteResponse(
        Long id,
        Long productId,
        String productName,
        String productBrand,
        String productSku,
        BigDecimal salePrice,
        Integer stockQuantity,
        LocalDateTime favoritedAt
) {
}
