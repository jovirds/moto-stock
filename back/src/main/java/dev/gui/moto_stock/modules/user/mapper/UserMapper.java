package dev.gui.moto_stock.modules.user.mapper;

import dev.gui.moto_stock.modules.user.dto.request.UserRequest;
import dev.gui.moto_stock.modules.user.dto.response.UserResponse;
import dev.gui.moto_stock.modules.user.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(UserRequest request) {
        if (request == null) {
            return null;
        }

        return User.builder()
                .name(request.name())
                .email(request.email())
                .password(request.password())
                .role(request.role())
                .build();
    }

    public UserResponse toResponse(User entity) {
        if (entity == null) {
            return null;
        }

        return new UserResponse(
                entity.getId(),
                entity.getName(),
                entity.getEmail(),
                entity.getRole(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }


    public void updateEntityFromRequest(UserRequest request, User entity) {
        if (request == null || entity == null) {
            return;
        }

        entity.setName(request.name());
        entity.setEmail(request.email());
        entity.setRole(request.role());

    }
}