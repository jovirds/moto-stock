package dev.gui.moto_stock.modules.catalog.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank(message = "O nome é obrigatório")
        String name,

        @NotBlank(message = "A descrição é obrigatória")
        String description,

        @NotBlank(message = "A marca é obrigatória")
        String brand,

        @NotBlank(message = "O modelo compatível é obrigatório")
        String compatibleModel,

        @NotBlank(message = "O código de barras é obrigatório")
        String barcode,

        @NotBlank(message = "O SKU é obrigatório")
        String SKU,

        @NotNull(message = "O preço de custo é obrigatório")
        @Positive(message = "O preço de custo deve ser maior que zero")
        BigDecimal costPrice,

        @NotNull(message = "O preço de venda é obrigatório")
        @Positive(message = "O preço de venda deve ser maior que zero")
        BigDecimal salePrice,

        @NotNull(message = "A quantidade em estoque é obrigatória")
        @PositiveOrZero(message = "O estoque não pode ser negativo")
        Integer stockQuantity,

        @NotNull(message = "O estoque mínimo é obrigatório")
        @PositiveOrZero(message = "O estoque mínimo não pode ser negativo")
        Integer minStock,

        @NotNull(message = "O status de atividade é obrigatório")
        Boolean isActive,

        @NotNull(message = "O ID da categoria é obrigatório")
        Long categoryId,

        @NotNull(message = "O ID do fornecedor é obrigatório")
        Long supplierId
) {
}
