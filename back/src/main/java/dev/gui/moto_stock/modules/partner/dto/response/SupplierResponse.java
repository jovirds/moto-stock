package dev.gui.moto_stock.modules.partner.dto.response;


import java.time.LocalDateTime;

public record SupplierResponse(

        Long id,
        String name,
        String cnpj,
        String email,
        String phone,
        String address,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
