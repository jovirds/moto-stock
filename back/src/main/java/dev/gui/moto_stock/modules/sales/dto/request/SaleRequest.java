package dev.gui.moto_stock.modules.sales.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record SaleRequest(

        Long customerId,

        @NotEmpty(message = "A venda deve conter pelo menos um item")
        @Valid
        List<SaleItemRequest> items
) {
}