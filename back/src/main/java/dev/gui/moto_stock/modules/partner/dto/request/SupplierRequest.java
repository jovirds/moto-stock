package dev.gui.moto_stock.modules.partner.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.br.CNPJ;

public record SupplierRequest(

        @NotBlank(message = "O nome é obrigatório")
        String name,

        @NotBlank(message = "O cnpj é obrigatório")
        @CNPJ(message = "O CNPJ informado é inválido")
        String cnpj,

        @NotBlank(message = "O email é obrigatório")
        @Email(message = "O email não está correto")
        String email,

        @NotBlank(message = "O número de telefone é obrigatório")
        String phone,

        @NotBlank(message = "O endereço é obrigatório")
        String address

) {
}
