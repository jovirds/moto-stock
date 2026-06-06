package dev.gui.moto_stock.modules.inventory.entity;

import dev.gui.moto_stock.core.common.BaseEntity;
import dev.gui.moto_stock.modules.catalog.entity.Product;
import dev.gui.moto_stock.modules.inventory.entity.enums.MovementType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tb_stock_movements")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class StockMovement extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private MovementType movementType;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private String observation;

    @Column(name = "user_id", nullable = false)
    private Long userId;

}