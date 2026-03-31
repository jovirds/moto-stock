package dev.gui.moto_stock.modules.user.dto.request;

import dev.gui.moto_stock.modules.user.entity.enums.AppRole;
import jakarta.validation.constraints.*;

public record UserRequest(
        @NotBlank(message = "O nome é obrigatório")
        String name,

        @NotBlank(message = "O email é obrigatório")
        @Email(message = "O email não está correto")
        String email,

        @NotBlank(message = "A senha é obrigatória")
        @Size(min = 6, message = "A senha deve ter no mínimo 6 caracteres")
        String password,

        @NotNull(message = "O cargo (role) é obrigatório")
        AppRole role
) {
}
