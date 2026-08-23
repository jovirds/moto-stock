package dev.gui.moto_stock.modules.partner.repository;

import dev.gui.moto_stock.modules.partner.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByCpf(String cpf);
    Optional<Customer> findByEmail(String email);

    @Query("""
            SELECT c FROM Customer c
            WHERE :search = '' OR lower(c.name) LIKE lower(concat('%', :search, '%'))
               OR lower(c.email) LIKE lower(concat('%', :search, '%'))
               OR lower(c.cpf) LIKE lower(concat('%', :search, '%'))
               OR lower(c.phone) LIKE lower(concat('%', :search, '%'))
            """)
    Page<Customer> findAllBySearch(@Param("search") String search, Pageable pageable);
}
