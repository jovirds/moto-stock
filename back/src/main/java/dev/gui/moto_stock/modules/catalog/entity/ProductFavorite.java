package dev.gui.moto_stock.modules.catalog.entity;

import dev.gui.moto_stock.core.common.BaseEntity;
import dev.gui.moto_stock.modules.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "tb_product_favorites",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_product_favorite_user_product",
                columnNames = {"user_id", "product_id"}
        )
)
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class ProductFavorite extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
}
