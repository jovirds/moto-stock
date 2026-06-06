package dev.gui.moto_stock.modules.user.entity;

import dev.gui.moto_stock.core.common.BaseEntity;
import dev.gui.moto_stock.modules.user.entity.enums.AppRole;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tb_users")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class User extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private AppRole role;
}
