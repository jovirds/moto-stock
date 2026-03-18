package dev.gui.moto_stock.modules.partner.repository;

import dev.gui.moto_stock.modules.partner.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Customer findByCpf(String cpf);

}
