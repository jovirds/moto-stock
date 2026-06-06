package dev.gui.moto_stock.modules.partner.mapper;

import dev.gui.moto_stock.modules.partner.dto.request.CustomerRequest;
import dev.gui.moto_stock.modules.partner.dto.response.CustomerResponse;
import dev.gui.moto_stock.modules.partner.entity.Customer;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface CustomerMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Customer toEntity(CustomerRequest customerRequest);

    CustomerResponse toResponse(Customer customer);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(
            CustomerRequest customerRequest,
            @MappingTarget Customer customer
    );
}
