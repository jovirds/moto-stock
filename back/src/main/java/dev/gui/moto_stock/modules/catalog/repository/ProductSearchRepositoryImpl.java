package dev.gui.moto_stock.modules.catalog.repository;

import dev.gui.moto_stock.modules.catalog.entity.Product;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Locale;

@Repository
public class ProductSearchRepositoryImpl implements ProductSearchRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Product> searchActiveProducts(String escapedTerm, int offset, int limit) {
        String pattern = toLikePattern(escapedTerm);
        String jpql = "SELECT p FROM Product p "
                + "JOIN FETCH p.category "
                + "JOIN FETCH p.supplier "
                + "WHERE p.isActive = true AND ("
                + "LOWER(p.name) LIKE '" + pattern + "' ESCAPE '\\' OR "
                + "LOWER(p.sku) LIKE '" + pattern + "' ESCAPE '\\' OR "
                + "LOWER(p.barcode) LIKE '" + pattern + "' ESCAPE '\\'"
                + ") ORDER BY p.name ASC, p.id ASC";

        return entityManager.createQuery(jpql, Product.class)
                .setFirstResult(offset)
                .setMaxResults(limit)
                .getResultList();
    }

    @Override
    public long countActiveProducts(String escapedTerm) {
        String pattern = toLikePattern(escapedTerm);
        String jpql = "SELECT COUNT(p) FROM Product p "
                + "WHERE p.isActive = true AND ("
                + "LOWER(p.name) LIKE '" + pattern + "' ESCAPE '\\' OR "
                + "LOWER(p.sku) LIKE '" + pattern + "' ESCAPE '\\' OR "
                + "LOWER(p.barcode) LIKE '" + pattern + "' ESCAPE '\\'"
                + ")";

        return entityManager.createQuery(jpql, Long.class)
                .getSingleResult();
    }

    private String toLikePattern(String escapedTerm) {
        return "%" + escapedTerm.toLowerCase(Locale.ROOT) + "%";
    }
}
