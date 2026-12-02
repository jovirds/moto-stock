package dev.gui.moto_stock.modules.sales.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record SaleResponse(
        Long id,
        Long customerId,
        String customerName,
        Long userId,
        BigDecimal discountPercentage,
        BigDecimal discountAmount,
        BigDecimal totalAmount,
        Boolean isActive,
        LocalDateTime createdAt,
        List<SaleItemResponse> items
) {
}
