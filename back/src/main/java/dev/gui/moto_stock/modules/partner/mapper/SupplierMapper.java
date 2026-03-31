package dev.gui.moto_stock.modules.partner.mapper;

import dev.gui.moto_stock.modules.partner.dto.request.SupplierRequest;
import dev.gui.moto_stock.modules.partner.dto.response.SupplierResponse;
import dev.gui.moto_stock.modules.partner.entity.Supplier;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class SupplierMapper {


    public Supplier toEntity(SupplierRequest supplierRequest){

        if (supplierRequest == null) return null;

        return Supplier.builder()
                .name(supplierRequest.name())
                .cnpj(supplierRequest.cnpj())
                .email(supplierRequest.email())
                .phone(supplierRequest.phone())
                .address(supplierRequest.address())
                .build();
    }

    public SupplierResponse toResponse(Supplier supplier){

        if (supplier == null) return null;

        return new SupplierResponse(
                supplier.getId(),
                supplier.getName(),
                supplier.getCnpj(),
                supplier.getEmail(),
                supplier.getPhone(),
                supplier.getAddress(),
                supplier.getCreatedAt(),
                supplier.getUpdatedAt()
        );
    }

    public void updateEntityFromRequest(Supplier supplier, SupplierRequest supplierRequest){

        if (supplierRequest == null || supplier == null) {
            return;
        }

        supplier.setName(supplierRequest.name());
        supplier.setCnpj(supplierRequest.cnpj());
        supplier.setEmail(supplier.getEmail());
        supplier.setPhone(supplierRequest.phone());
        supplier.setAddress(supplierRequest.address());
        supplier.setUpdatedAt(LocalDateTime.now());
    }
}
