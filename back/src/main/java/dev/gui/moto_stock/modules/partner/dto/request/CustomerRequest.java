package dev.gui.moto_stock.modules.partner.dto.request;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.br.CPF;

public record CustomerRequest(

        @NotBlank(message = "O nome é obrigatório")
        String name,

        @NotBlank(message = "O CPF é obrigatório")
        @CPF(message = "O CPF informado é inválido")
        String cpf,

        @NotBlank(message = "O email é obrigatório")
        @Email(message = "O email não está correto")
        String email,

        @NotBlank(message = "O número de telefone é obrigatório")
        String phone

) {
}
