package dev.gui.moto_stock.modules.inventory.mapper;

import dev.gui.moto_stock.modules.catalog.entity.Product;
import dev.gui.moto_stock.modules.inventory.dto.request.StockMovementRequest;
import dev.gui.moto_stock.modules.inventory.dto.response.StockMovementResponse;
import dev.gui.moto_stock.modules.inventory.entity.StockMovement;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface StockMovementMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "product", source = "product")
    StockMovement toEntity(
            StockMovementRequest request,
            Product product
    );

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "product.name")
    StockMovementResponse toResponse(StockMovement stockMovement);
}