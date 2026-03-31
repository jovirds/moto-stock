package dev.gui.moto_stock.modules.partner.mapper;

import dev.gui.moto_stock.modules.partner.dto.request.CustomerRequest;
import dev.gui.moto_stock.modules.partner.dto.response.CustomerResponse;
import dev.gui.moto_stock.modules.partner.entity.Customer;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class CustomerMapper {

    public Customer toEntity(CustomerRequest customerRequest) {

        if (customerRequest == null) {
            return null;
        }

        return Customer.builder()
                .name(customerRequest.name())
                .cpf(customerRequest.cpf())
                .email(customerRequest.email())
                .phone(customerRequest.phone())
                .build();
    }


    public CustomerResponse toResponse(Customer customer) {

        if (customer == null) {
            return null;
        }

        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getCpf(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getCreatedAt(),
                customer.getUpdatedAt()
        );
    }

    public void updateEntityFromRequest(CustomerRequest customerRequest, Customer customer) {

        if (customerRequest == null || customer == null) {
            return;
        }

        customer.setName(customerRequest.name());
        customer.setCpf(customerRequest.cpf());
        customer.setEmail(customerRequest.email());
        customer.setPhone(customerRequest.phone());
        customer.setUpdatedAt(LocalDateTime.now());
    }
}