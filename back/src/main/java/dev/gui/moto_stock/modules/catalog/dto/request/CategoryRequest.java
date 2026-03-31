package dev.gui.moto_stock.modules.catalog.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CategoryRequest (
        @NotBlank(message = "O nome é obrigatório")
        String name,
        @NotBlank(message = "A descrição é obrigatória")
        String description
){
}
