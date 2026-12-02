package dev.gui.moto_stock.modules.sales.mapper;

import dev.gui.moto_stock.modules.catalog.entity.Product;
import dev.gui.moto_stock.modules.partner.entity.Customer;
import dev.gui.moto_stock.modules.sales.dto.request.SaleItemRequest;
import dev.gui.moto_stock.modules.sales.dto.request.SaleRequest;
import dev.gui.moto_stock.modules.sales.dto.response.SaleItemResponse;
import dev.gui.moto_stock.modules.sales.dto.response.SaleResponse;
import dev.gui.moto_stock.modules.sales.entity.Sale;
import dev.gui.moto_stock.modules.sales.entity.SaleItem;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface SaleMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "customer", source = "customer")
    @Mapping(target = "userId", source = "userId")
    @Mapping(target = "totalAmount", expression = "java(java.math.BigDecimal.ZERO)")
    @Mapping(target = "discountPercentage", expression = "java(java.math.BigDecimal.ZERO)")
    @Mapping(target = "discountAmount", expression = "java(java.math.BigDecimal.ZERO)")
    @Mapping(target = "items", ignore = true)
    @Mapping(target = "isActive", constant = "true")
    Sale toEntity(SaleRequest request, Customer customer, Long userId);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "product", source = "product")
    @Mapping(target = "quantity", source = "request.quantity")
    @Mapping(target = "unitPrice", source = "product.salePrice")
    @Mapping(target = "sale", ignore = true)
    @Mapping(target = "subTotal", ignore = true)
    SaleItem toItemEntity(SaleItemRequest request, Product product);

    @Mapping(target = "customerId", source = "customer.id")
    @Mapping(target = "customerName", expression = "java(getCustomerName(sale))")
    @Mapping(target = "items", source = "items")
    SaleResponse toResponse(Sale sale);

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "product.name")
    @Mapping(target = "subTotal", expression = "java(calculateSubTotal(item))")
    SaleItemResponse toItemResponse(SaleItem item);

    default String getCustomerName(Sale sale) {
        if (sale == null || sale.getCustomer() == null) {
            return "Venda Avulsa";
        }

        return sale.getCustomer().getName();
    }

    default BigDecimal calculateSubTotal(SaleItem item) {
        if (item == null || item.getUnitPrice() == null || item.getQuantity() == null) {
            return BigDecimal.ZERO;
        }

        return item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
    }
}
