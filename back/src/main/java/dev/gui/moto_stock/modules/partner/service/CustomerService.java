package dev.gui.moto_stock.modules.partner.service;

import dev.gui.moto_stock.modules.partner.dto.request.CustomerRequest;
import dev.gui.moto_stock.modules.partner.dto.response.CustomerResponse;
import dev.gui.moto_stock.modules.partner.ensurer.CustomerEnsurer;
import dev.gui.moto_stock.modules.partner.entity.Customer;
import dev.gui.moto_stock.modules.partner.mapper.CustomerMapper;
import dev.gui.moto_stock.modules.partner.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    private final CustomerMapper customerMapper;

    private final CustomerEnsurer customerEnsurer;

    // POST
    @Transactional
    public CustomerResponse createCustomer(CustomerRequest request) {

        customerEnsurer.ensureCpfNotExists(request.cpf());
        customerEnsurer.ensureEmailNotExists(request.email());

        Customer customerToSave = customerMapper.toEntity(request);
        Customer savedCustomer = customerRepository.save(customerToSave);

        return customerMapper.toResponse(savedCustomer);
    }

    // GET
    public Page<CustomerResponse> listAllCustomers(String search, Pageable pageable) {
        return customerRepository.findAllBySearch(search.trim(), pageable).map(customerMapper::toResponse);
    }

    public CustomerResponse listCustomerById(Long id) {

        Customer customer = customerEnsurer.ensureCustomerExists(id);
        return customerMapper.toResponse(customer);
    }

    public CustomerResponse findCustomerByCpf(String cpf) {

        Customer customer = customerEnsurer.ensureCustomerExistsByCpf(cpf);
        return customerMapper.toResponse(customer);
    }

    // UPDATE
    @Transactional
    public CustomerResponse updateCustomer(Long id, CustomerRequest request) {

        Customer existingCustomer = customerEnsurer.ensureCustomerExists(id);

        customerEnsurer.ensureCpfAvailableForUpdate(request.cpf(), existingCustomer.getCpf());
        customerEnsurer.ensureEmailAvailableForUpdate(request.email(), existingCustomer.getEmail());

        customerMapper.updateEntityFromRequest(request, existingCustomer);
        Customer updatedCustomer = customerRepository.save(existingCustomer);

        return customerMapper.toResponse(updatedCustomer);
    }

    // DELETE
    @Transactional
    public void deleteCustomer(Long id) {
        Customer existingCustomer = customerEnsurer.ensureCustomerExists(id);

        customerEnsurer.ensureCustomerHasNoLinkedSales(id);

        customerRepository.delete(existingCustomer);
    }
}
