package dev.gui.moto_stock.modules.catalog.repository;

import dev.gui.moto_stock.modules.catalog.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findByName(String name);

    @Query("""
            SELECT c FROM Category c
            WHERE :search = '' OR lower(c.name) LIKE lower(concat('%', :search, '%'))
               OR lower(c.description) LIKE lower(concat('%', :search, '%'))
            """)
    Page<Category> findAllBySearch(@Param("search") String search, Pageable pageable);
}
