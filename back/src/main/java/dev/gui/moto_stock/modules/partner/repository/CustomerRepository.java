package dev.gui.moto_stock.modules.partner.repository;

import dev.gui.moto_stock.modules.partner.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByCpf(String cpf);
    Optional<Customer> findByEmail(String email);
}
