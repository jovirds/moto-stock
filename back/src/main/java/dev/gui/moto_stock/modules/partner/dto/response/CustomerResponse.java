package dev.gui.moto_stock.modules.partner.dto.response;

import java.time.LocalDateTime;

public record CustomerResponse (
        Long id,
        String name,
        String cpf,
        String email,
        String phone,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
){
}
