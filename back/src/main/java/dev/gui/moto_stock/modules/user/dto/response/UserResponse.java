package dev.gui.moto_stock.modules.user.dto.response;

import dev.gui.moto_stock.modules.user.entity.enums.AppRole;

import java.time.LocalDateTime;

public record UserResponse (
        Long id,
        String name,
        String email,
        AppRole role,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
){
}
