package dev.gui.moto_stock.modules.catalog.entity;

import dev.gui.moto_stock.core.model.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "tb_products")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class Product extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private String brand;

    @Column(nullable = false)
    private String compatibleModel;

    @Column(nullable = false)
    private String barcode;

    @Column(nullable = false)
    private String SKU;

    @Column(nullable = false)
    private BigDecimal costPrice;

    @Column(nullable = false)
    private BigDecimal salePrice;

    @Column(nullable = false)
    private Integer stockQuantity;

    @Column(nullable = false)
    private Integer minStock;

    @Column(nullable = false)
    private Boolean isActive;

    @Column(nullable = false)
    private Long categoryId;

    @Column(nullable = false)
    private Long supplierId;


}
