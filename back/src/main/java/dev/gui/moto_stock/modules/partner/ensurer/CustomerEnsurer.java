package dev.gui.moto_stock.modules.partner.ensurer;

import dev.gui.moto_stock.core.exception.BusinessRuleException;
import dev.gui.moto_stock.core.exception.ResourceNotFoundException;
import dev.gui.moto_stock.modules.partner.entity.Customer;
import dev.gui.moto_stock.modules.partner.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CustomerEnsurer {

    private final CustomerRepository customerRepository;


    public void ensureCpfNotExists(String cpf) {
        if (customerRepository.findByCpf(cpf).isPresent()) {
            throw new BusinessRuleException("Já existe um cliente cadastrado com este CPF: " + cpf);
        }
    }

    public void ensureEmailNotExists(String email) {
        if (customerRepository.findByEmail(email).isPresent()) {
            throw new BusinessRuleException("Já existe um cliente cadastrado com este e-mail: " + email);
        }
    }


    public void ensureCpfAvailableForUpdate(String newCpf, String existingCpf) {
        if (!existingCpf.equals(newCpf) && customerRepository.findByCpf(newCpf).isPresent()) {
            throw new BusinessRuleException("Já existe outro cliente cadastrado com este CPF: " + newCpf);
        }
    }

    public void ensureEmailAvailableForUpdate(String newEmail, String existingEmail) {
        if (!existingEmail.equals(newEmail) && customerRepository.findByEmail(newEmail).isPresent()) {
            throw new BusinessRuleException("Já existe outro cliente cadastrado com este e-mail: " + newEmail);
        }
    }


    public Customer ensureCustomerExists(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com o ID: " + id));
    }

    public Customer ensureCustomerExistsByCpf(String cpf) {
        return customerRepository.findByCpf(cpf)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com o CPF: " + cpf));
    }
}
