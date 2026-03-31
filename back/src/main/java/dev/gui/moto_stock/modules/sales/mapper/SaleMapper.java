package dev.gui.moto_stock.modules.sales.mapper;

import dev.gui.moto_stock.modules.catalog.entity.Product;
import dev.gui.moto_stock.modules.partner.entity.Customer;
import dev.gui.moto_stock.modules.sales.dto.request.SaleItemRequest;
import dev.gui.moto_stock.modules.sales.dto.request.SaleRequest;
import dev.gui.moto_stock.modules.sales.dto.response.SaleItemResponse;
import dev.gui.moto_stock.modules.sales.dto.response.SaleResponse;
import dev.gui.moto_stock.modules.sales.entity.Sale;
import dev.gui.moto_stock.modules.sales.entity.SaleItem;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class SaleMapper {

    public Sale toEntity(SaleRequest request, Customer customer) {
        if (request == null) return null;

        return Sale.builder()
                .customer(customer)
                .userId(request.userId())
                .totalAmount(BigDecimal.ZERO)
                .build();
    }

    public SaleItem toItemEntity(SaleItemRequest request, Product product) {
        if (request == null || product == null) return null;

        return SaleItem.builder()
                .product(product)
                .quantity(request.quantity())
                .unitPrice(product.getSalePrice())
                .build();
    }

    public SaleResponse toResponse(Sale sale) {
        if (sale == null) return null;

        List<SaleItemResponse> itemsResponse = sale.getItems().stream()
                .map(this::toItemResponse)
                .toList();

        String customerName = (sale.getCustomer() != null) ? sale.getCustomer().getName() : "Venda Avulsa";
        Long customerId = (sale.getCustomer() != null) ? sale.getCustomer().getId() : null;

        return new SaleResponse(
                sale.getId(),
                customerId,
                customerName,
                sale.getUserId(),
                sale.getTotalAmount(),
                sale.getCreatedAt(),
                itemsResponse
        );
    }

    public SaleItemResponse toItemResponse(SaleItem item) {
        if (item == null) return null;

        BigDecimal subTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));

        return new SaleItemResponse(
                item.getId(),
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getQuantity(),
                item.getUnitPrice(),
                subTotal
        );
    }
}