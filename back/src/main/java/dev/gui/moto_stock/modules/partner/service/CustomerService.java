package dev.gui.moto_stock.modules.partner.service;

import dev.gui.moto_stock.modules.partner.dto.request.CustomerRequest;
import dev.gui.moto_stock.modules.partner.dto.response.CustomerResponse;
import dev.gui.moto_stock.modules.partner.entity.Customer;
import dev.gui.moto_stock.modules.partner.mapper.CustomerMapper;
import dev.gui.moto_stock.modules.partner.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {


    private final CustomerRepository customerRepository;

    private final CustomerMapper customerMapper;

    // POST
    @Transactional
    public CustomerResponse createCustomer(CustomerRequest request) {

        if (customerRepository.findByCpf(request.cpf()).isPresent()) {
            throw new IllegalArgumentException("Já existe um cliente cadastrado com este CPF: " + request.cpf());
        }

        if (customerRepository.findByEmail(request.email()).isPresent()) {
            throw new IllegalArgumentException("Já existe um cliente cadastrado com este e-mail: " + request.email());
        }

        Customer customerToSave = customerMapper.toEntity(request);

        Customer savedCustomer = customerRepository.save(customerToSave);

        return customerMapper.toResponse(savedCustomer);
    }

    // GET
    public List<CustomerResponse> listAllCustomers() {

        return customerRepository.findAll()
                .stream()
                .map(customerMapper::toResponse)
                .toList();
    }

    public CustomerResponse listCustomerById(Long id) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado com o ID: " + id));

        return customerMapper.toResponse(customer);
    }

    public CustomerResponse findCustomerByCpf(String cpf) {

        Customer customer = customerRepository.findByCpf(cpf)
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado com o CPF: " + cpf));

        return customerMapper.toResponse(customer);
    }

    // UPDATE
    @Transactional
    public CustomerResponse updateCustomer(Long id, CustomerRequest request) {

        Customer existingCustomer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado com o ID: " + id));

        if (!existingCustomer.getCpf().equals(request.cpf()) &&
                customerRepository.findByCpf(request.cpf()).isPresent()) {
            throw new IllegalArgumentException("Já existe outro cliente cadastrado com este CPF: " + request.cpf());
        }

        if (!existingCustomer.getEmail().equals(request.email()) &&
                customerRepository.findByEmail(request.email()).isPresent()) {
            throw new IllegalArgumentException("Já existe outro cliente cadastrado com este e-mail: " + request.email());
        }

        customerMapper.updateEntityFromRequest(request, existingCustomer);

        Customer updatedCustomer = customerRepository.save(existingCustomer);

        return customerMapper.toResponse(updatedCustomer);
    }

    // DELETE
    @Transactional
    public void deleteCustomer(Long id) {

        Customer existingCustomer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado com o ID: " + id));

        customerRepository.save(existingCustomer);
    }
}