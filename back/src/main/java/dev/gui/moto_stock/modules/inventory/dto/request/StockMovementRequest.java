package dev.gui.moto_stock.modules.inventory.dto.request;

import dev.gui.moto_stock.modules.inventory.entity.enums.MovementType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record StockMovementRequest(

        @NotNull(message = "O ID do produto é obrigatório")
        Long productId,

        @NotNull(message = "O tipo de movimentação (IN/OUT) é obrigatório")
        MovementType movementType,

        @NotNull(message = "A quantidade é obrigatória")
        @Positive(message = "A quantidade deve ser maior que zero")
        Integer quantity,

        @NotBlank(message = "A observação é obrigatória")
        String observation,

        @NotNull(message = "O ID do usuário responsável é obrigatório")
        Long userId
) {
}