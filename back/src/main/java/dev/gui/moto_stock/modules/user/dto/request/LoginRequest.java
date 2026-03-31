package dev.gui.moto_stock.modules.user.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest (

        @NotBlank(message = "O email é obrigatório")
        @Email(message = "O email não está correto")
        String email,

        @NotBlank(message = "A senha é obrigatório")
        String password
){
}
