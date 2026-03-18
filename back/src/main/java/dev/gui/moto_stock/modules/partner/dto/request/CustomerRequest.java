package dev.gui.moto_stock.modules.partner.dto.request;


import jakarta.validation.constraints.NotBlank;

public record CustomerRequest(

        @NotBlank(message = "O nome é obrigatório")
        String name,

        @NotBlank(message = "O CPF é obrigatório")
        String cpf,

        @NotBlank(message = "O email é obrigatório")
        String email,

        @NotBlank(message = "O número de telefone é obrigatório")
        String phone

) {
}
