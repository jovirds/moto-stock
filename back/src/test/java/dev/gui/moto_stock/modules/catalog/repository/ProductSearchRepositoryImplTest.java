package dev.gui.moto_stock.modules.catalog.repository;

import dev.gui.moto_stock.modules.catalog.entity.Product;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductSearchRepositoryImplTest {

    @Mock
    private EntityManager entityManager;

    @Mock
    private TypedQuery<Product> productQuery;

    @Mock
    private TypedQuery<Long> countQuery;

    private ProductSearchRepositoryImpl repository;

    @BeforeEach
    void setUp() {
        repository = new ProductSearchRepositoryImpl();
        ReflectionTestUtils.setField(repository, "entityManager", entityManager);
    }

    @Test
    void searchActiveProducts_shouldUseNamedParameterFetchJoinStableOrderAndPagination() {
        when(entityManager.createQuery(anyString(), eq(Product.class))).thenReturn(productQuery);
        when(productQuery.setParameter(eq("pattern"), eq("%filtro%"))).thenReturn(productQuery);
        when(productQuery.setFirstResult(20)).thenReturn(productQuery);
        when(productQuery.setMaxResults(10)).thenReturn(productQuery);
        when(productQuery.getResultList()).thenReturn(List.of());

        List<Product> result = repository.searchActiveProducts("FILTRO", 20, 10);

        assertThat(result).isEmpty();

        ArgumentCaptor<String> jpqlCaptor = ArgumentCaptor.forClass(String.class);
        verify(entityManager).createQuery(jpqlCaptor.capture(), eq(Product.class));
        String jpql = jpqlCaptor.getValue();

        assertThat(jpql).contains("JOIN FETCH p.category");
        assertThat(jpql).contains("JOIN FETCH p.supplier");
        assertThat(jpql).contains("p.isActive = true");
        assertThat(jpql).contains("LOWER(p.name) LIKE :pattern ESCAPE '\\'");
        assertThat(jpql).contains("LOWER(p.sku) LIKE :pattern ESCAPE '\\'");
        assertThat(jpql).contains("LOWER(p.barcode) LIKE :pattern ESCAPE '\\'");
        assertThat(jpql).contains("ORDER BY p.name ASC, p.id ASC");

        verify(productQuery).setParameter("pattern", "%filtro%");
        verify(productQuery).setFirstResult(20);
        verify(productQuery).setMaxResults(10);
    }

    @Test
    void countActiveProducts_shouldUseNamedParameterWithoutFetchJoin() {
        when(entityManager.createQuery(anyString(), eq(Long.class))).thenReturn(countQuery);
        when(countQuery.setParameter(eq("pattern"), eq("%' or '1'='1%"))).thenReturn(countQuery);
        when(countQuery.getSingleResult()).thenReturn(0L);

        long count = repository.countActiveProducts("' OR '1'='1");

        assertThat(count).isZero();

        ArgumentCaptor<String> jpqlCaptor = ArgumentCaptor.forClass(String.class);
        verify(entityManager).createQuery(jpqlCaptor.capture(), eq(Long.class));
        String jpql = jpqlCaptor.getValue();

        assertThat(jpql).contains("SELECT COUNT(p) FROM Product p");
        assertThat(jpql).doesNotContain("FETCH");
        assertThat(jpql).contains("p.isActive = true");
        assertThat(jpql).doesNotContain("' OR '1'='1");

        verify(countQuery).setParameter("pattern", "%' or '1'='1%");
    }
}
