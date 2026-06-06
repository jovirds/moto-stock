package dev.gui.moto_stock.modules.catalog.mapper;

import dev.gui.moto_stock.modules.catalog.dto.request.ProductRequest;
import dev.gui.moto_stock.modules.catalog.dto.response.ProductResponse;
import dev.gui.moto_stock.modules.catalog.entity.Category;
import dev.gui.moto_stock.modules.catalog.entity.Product;
import dev.gui.moto_stock.modules.partner.entity.Supplier;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface ProductMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "name", source = "productRequest.name")
    @Mapping(target = "description", source = "productRequest.description")
    @Mapping(target = "brand", source = "productRequest.brand")
    @Mapping(target = "compatibleModel", source = "productRequest.compatibleModel")
    @Mapping(target = "barcode", source = "productRequest.barcode")
    @Mapping(target = "sku", source = "productRequest.SKU")
    @Mapping(target = "costPrice", source = "productRequest.costPrice")
    @Mapping(target = "salePrice", source = "productRequest.salePrice")
    @Mapping(target = "stockQuantity", source = "productRequest.stockQuantity")
    @Mapping(target = "minStock", source = "productRequest.minStock")
    @Mapping(target = "isActive", source = "productRequest.isActive")
    @Mapping(target = "category", source = "category")
    @Mapping(target = "supplier", source = "supplier")
    Product toEntity(
            ProductRequest productRequest,
            Category category,
            Supplier supplier
    );

    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "supplierId", source = "supplier.id")
    @Mapping(target = "SKU", source = "sku")
    ProductResponse toResponse(Product product);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "name", source = "productRequest.name")
    @Mapping(target = "description", source = "productRequest.description")
    @Mapping(target = "brand", source = "productRequest.brand")
    @Mapping(target = "compatibleModel", source = "productRequest.compatibleModel")
    @Mapping(target = "barcode", source = "productRequest.barcode")
    @Mapping(target = "sku", source = "productRequest.SKU")
    @Mapping(target = "costPrice", source = "productRequest.costPrice")
    @Mapping(target = "salePrice", source = "productRequest.salePrice")
    @Mapping(target = "stockQuantity", source = "productRequest.stockQuantity")
    @Mapping(target = "minStock", source = "productRequest.minStock")
    @Mapping(target = "isActive", source = "productRequest.isActive")
    @Mapping(target = "category", source = "category")
    @Mapping(target = "supplier", source = "supplier")
    void updateEntityFromRequest(
            ProductRequest productRequest,
            @MappingTarget Product product,
            Category category,
            Supplier supplier
    );
}
