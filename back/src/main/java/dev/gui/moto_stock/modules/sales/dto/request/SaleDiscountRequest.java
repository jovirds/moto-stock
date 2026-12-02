package dev.gui.moto_stock.modules.sales.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record SaleDiscountRequest(
        @NotNull(message = "O percentual de desconto é obrigatório")
        @Positive(message = "O percentual de desconto deve ser maior que zero")
        @DecimalMax(value = "100.00", message = "O percentual de desconto deve ser no máximo 100")
        BigDecimal percentage
) {
}
