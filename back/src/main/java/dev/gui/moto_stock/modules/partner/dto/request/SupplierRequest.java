package dev.gui.moto_stock.modules.partner.dto.request;

import jakarta.validation.constraints.NotBlank;

public record SupplierRequest(

        @NotBlank(message = "O nome é obrigatório")
        String name,

        @NotBlank(message = "O cnpj é obrigatório")
        String cnpj,

        @NotBlank(message = "O email é obrigatório")
        String email,

        @NotBlank(message = "O número de telefone é obrigatório")
        String phone,

        @NotBlank(message = "O endereço é obrigatório")
        String address

) {
}
