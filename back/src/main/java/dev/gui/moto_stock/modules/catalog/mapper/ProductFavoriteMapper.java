package dev.gui.moto_stock.modules.catalog.mapper;

import dev.gui.moto_stock.modules.catalog.dto.response.ProductFavoriteResponse;
import dev.gui.moto_stock.modules.catalog.entity.ProductFavorite;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductFavoriteMapper {

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "product.name")
    @Mapping(target = "productBrand", source = "product.brand")
    @Mapping(target = "productSku", source = "product.sku")
    @Mapping(target = "salePrice", source = "product.salePrice")
    @Mapping(target = "stockQuantity", source = "product.stockQuantity")
    @Mapping(target = "favoritedAt", source = "createdAt")
    ProductFavoriteResponse toResponse(ProductFavorite productFavorite);
}
