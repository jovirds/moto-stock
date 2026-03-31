package dev.gui.moto_stock.modules.sales.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record SaleRequest(

        Long customerId,

        @NotNull(message = "O ID do usuário (vendedor) é obrigatório")
        Long userId,

        @NotEmpty(message = "A venda deve conter pelo menos um item")
        @Valid
        List<SaleItemRequest> items
) {
}