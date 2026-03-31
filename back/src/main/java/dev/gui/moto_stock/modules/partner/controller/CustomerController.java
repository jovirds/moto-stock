package dev.gui.moto_stock.modules.partner.controller;

import dev.gui.moto_stock.modules.partner.dto.request.CustomerRequest;
import dev.gui.moto_stock.modules.partner.dto.response.CustomerResponse;
import dev.gui.moto_stock.modules.partner.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {


    private final CustomerService customerService;


    // POST
    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(@RequestBody @Valid CustomerRequest request) {

        CustomerResponse createdCustomer = customerService.createCustomer(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(createdCustomer);
    }

    // GET
    @GetMapping
    public ResponseEntity<List<CustomerResponse>> listAllCustomers() {

        List<CustomerResponse> customers = customerService.listAllCustomers();

        return ResponseEntity.ok(customers);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> listCustomerById(@PathVariable("id") Long id) {

        CustomerResponse customer = customerService.listCustomerById(id);

        return ResponseEntity.ok(customer);
    }

    @GetMapping("/cpf/{cpf}")
    public ResponseEntity<CustomerResponse> findCustomerByCpf(@PathVariable("cpf") String cpf) {

        CustomerResponse customer = customerService.findCustomerByCpf(cpf);

        return ResponseEntity.ok(customer);
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable("id") Long id,
            @RequestBody @Valid CustomerRequest request) {

        CustomerResponse updatedCustomer = customerService.updateCustomer(id, request);

        return ResponseEntity.ok(updatedCustomer);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable("id") Long id) {

        customerService.deleteCustomer(id);

        return ResponseEntity.noContent().build();
    }
}