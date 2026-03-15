package dev.gui.moto_stock.modules.catalog.mapper;

import dev.gui.moto_stock.modules.catalog.dto.request.ProductRequest;
import dev.gui.moto_stock.modules.catalog.dto.response.ProductResponse;
import dev.gui.moto_stock.modules.catalog.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public Product toEntity(ProductRequest productRequest) {
        if (productRequest == null) {
            return null;
        }

        return Product.builder()
                .name(productRequest.name())
                .description(productRequest.description())
                .brand(productRequest.brand())
                .compatibleModel(productRequest.compatibleModel())
                .barcode(productRequest.barcode())
                .SKU(productRequest.SKU())
                .costPrice(productRequest.costPrice())
                .salePrice(productRequest.salePrice())
                .stockQuantity(productRequest.stockQuantity())
                .minStock(productRequest.minStock())
                .isActive(productRequest.isActive())
                .categoryId(productRequest.categoryId())
                .supplierId(productRequest.supplierId())
                .build();
    }

    public ProductResponse toResponse(Product product) {
        if (product == null) {
            return null;
        }

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getBrand(),
                product.getCompatibleModel(),
                product.getBarcode(),
                product.getSKU(),
                product.getCostPrice(),
                product.getSalePrice(),
                product.getStockQuantity(),
                product.getMinStock(),
                product.getIsActive(),
                product.getCategoryId(),
                product.getSupplierId(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }

    public void updateEntityFromRequest(ProductRequest productRequest, Product product) {
        if (productRequest == null || product == null) {
            return;
        }

        product.setName(productRequest.name());
        product.setDescription(productRequest.description());
        product.setBrand(productRequest.brand());
        product.setCompatibleModel(productRequest.compatibleModel());
        product.setBarcode(productRequest.barcode());
        product.setSKU(productRequest.SKU());
        product.setCostPrice(productRequest.costPrice());
        product.setSalePrice(productRequest.salePrice());
        product.setStockQuantity(productRequest.stockQuantity());
        product.setMinStock(productRequest.minStock());
        product.setIsActive(productRequest.isActive());
        product.setCategoryId(productRequest.categoryId());
        product.setSupplierId(productRequest.supplierId());
    }
}