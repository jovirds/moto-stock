package dev.gui.moto_stock.modules.catalog.service;

import dev.gui.moto_stock.core.exception.BusinessRuleException;
import dev.gui.moto_stock.modules.catalog.dto.response.ProductPageResponse;
import dev.gui.moto_stock.modules.catalog.dto.response.ProductResponse;
import dev.gui.moto_stock.modules.catalog.ensurer.ProductEnsurer;
import dev.gui.moto_stock.modules.catalog.entity.Category;
import dev.gui.moto_stock.modules.catalog.entity.Product;
import dev.gui.moto_stock.modules.catalog.mapper.ProductMapper;
import dev.gui.moto_stock.modules.catalog.repository.ProductRepository;
import dev.gui.moto_stock.modules.catalog.repository.ProductSearchRepository;
import dev.gui.moto_stock.modules.partner.entity.Supplier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductSearchRepository productSearchRepository;

    @Mock
    private ProductMapper productMapper;

    @Mock
    private ProductEnsurer productEnsurer;

    @InjectMocks
    private ProductService productService;

    @Test
    void searchProducts_shouldReturnPagedResultsAndTotalCounts() {
        List<Product> all = List.of(
                buildProduct(1L, "Amortecedor A", "SKU-1", "789001", true),
                buildProduct(2L, "Amortecedor B", "SKU-2", "789002", true),
                buildProduct(3L, "Amortecedor C", "SKU-3", "789003", true),
                buildProduct(4L, "Amortecedor D", "SKU-4", "789004", true),
                buildProduct(5L, "Amortecedor E", "SKU-5", "789005", true)
        );

        when(productSearchRepository.searchActiveProducts("amortecedor", 0, 2)).thenReturn(all.subList(0, 2));
        when(productSearchRepository.searchActiveProducts("amortecedor", 2, 2)).thenReturn(all.subList(2, 4));
        when(productSearchRepository.searchActiveProducts("amortecedor", 4, 2)).thenReturn(all.subList(4, 5));
        when(productSearchRepository.countActiveProducts("amortecedor")).thenReturn(5L);

        for (Product p : all) {
            when(productMapper.toResponse(p)).thenReturn(toResponse(p));
        }

        ProductPageResponse page0 = productService.searchProducts("amortecedor", 0, 2);
        ProductPageResponse page1 = productService.searchProducts("amortecedor", 1, 2);
        ProductPageResponse page2 = productService.searchProducts("amortecedor", 2, 2);

        assertThat(page0.content()).hasSize(2);
        assertThat(page0.page()).isZero();
        assertThat(page0.size()).isEqualTo(2);
        assertThat(page0.totalElements()).isEqualTo(5L);
        assertThat(page0.totalPages()).isEqualTo(3);

        List<Long> collectedIds = new ArrayList<>();
        page0.content().forEach(r -> collectedIds.add(r.id()));
        page1.content().forEach(r -> collectedIds.add(r.id()));
        page2.content().forEach(r -> collectedIds.add(r.id()));

        Set<Long> uniqueIds = new HashSet<>(collectedIds);
        assertThat(collectedIds).hasSize(5);
        assertThat(uniqueIds).containsExactlyInAnyOrder(1L, 2L, 3L, 4L, 5L);
    }

    @Test
    void searchProducts_shouldReturnZeroTotalPagesWhenEmpty() {
        when(productSearchRepository.searchActiveProducts("inexistente", 0, 10)).thenReturn(List.of());
        when(productSearchRepository.countActiveProducts("inexistente")).thenReturn(0L);

        ProductPageResponse response = productService.searchProducts("inexistente", 0, 10);

        assertThat(response.content()).isEmpty();
        assertThat(response.totalElements()).isZero();
        assertThat(response.totalPages()).isZero();
    }

    @Test
    void searchProducts_shouldEscapeWildcardsAndBackslash() {
        when(productSearchRepository.searchActiveProducts("100\\%\\_\\\\item", 0, 10)).thenReturn(List.of());
        when(productSearchRepository.countActiveProducts("100\\%\\_\\\\item")).thenReturn(0L);

        ProductPageResponse response = productService.searchProducts("  100%_\\item  ", 0, 10);

        assertThat(response.content()).isEmpty();
        verify(productSearchRepository).searchActiveProducts("100\\%\\_\\\\item", 0, 10);
        verify(productSearchRepository).countActiveProducts("100\\%\\_\\\\item");
    }

    @Test
    void searchProducts_shouldHandleSingleQuotesAndSqlExpressionAsLiteral() {
        String payload = "' OR '1'='1";
        when(productSearchRepository.searchActiveProducts(payload, 0, 10)).thenReturn(List.of());
        when(productSearchRepository.countActiveProducts(payload)).thenReturn(0L);

        ProductPageResponse response = productService.searchProducts(payload, 0, 10);

        assertThat(response.content()).isEmpty();
        assertThat(response.totalElements()).isZero();
        verify(productSearchRepository).searchActiveProducts(payload, 0, 10);
    }

    @Test
    void searchProducts_shouldThrowWhenQueryIsBlankOrNull() {
        assertThatThrownBy(() -> productService.searchProducts("   ", 0, 10))
                .isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(() -> productService.searchProducts(null, 0, 10))
                .isInstanceOf(BusinessRuleException.class);
        verifyNoInteractions(productSearchRepository);
    }

    @Test
    void searchProducts_shouldThrowWhenPageIsNegative() {
        assertThatThrownBy(() -> productService.searchProducts("capacete", -1, 10))
                .isInstanceOf(BusinessRuleException.class);
        verifyNoInteractions(productSearchRepository);
    }

    @Test
    void searchProducts_shouldThrowWhenSizeIsOutOfBounds() {
        // size acima de 100 retorna 400 (BusinessRuleException) seguindo MAX_PAGE_SIZE = 100
        assertThatThrownBy(() -> productService.searchProducts("capacete", 0, 0))
                .isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(() -> productService.searchProducts("capacete", 0, 101))
                .isInstanceOf(BusinessRuleException.class);
        verifyNoInteractions(productSearchRepository);
    }

    private Product buildProduct(Long id, String name, String sku, String barcode, boolean active) {
        Category category = Category.builder().name("Peças").description("Peças").build();
        category.setId(10L);
        Supplier supplier = Supplier.builder().name("Fornecedor").cnpj("00000000000100")
                .email("f@email.com").phone("11999999999").address("Rua A").build();
        supplier.setId(20L);

        Product product = Product.builder()
                .name(name)
                .description("Desc")
                .brand("Marca")
                .compatibleModel("CG 160")
                .barcode(barcode)
                .sku(sku)
                .costPrice(BigDecimal.TEN)
                .salePrice(BigDecimal.valueOf(20))
                .stockQuantity(5)
                .minStock(1)
                .isActive(active)
                .category(category)
                .supplier(supplier)
                .build();
        product.setId(id);
        return product;
    }

    private ProductResponse toResponse(Product p) {
        return new ProductResponse(
                p.getId(), p.getName(), p.getDescription(), p.getBrand(),
                p.getCompatibleModel(), p.getBarcode(), p.getSku(),
                p.getCostPrice(), p.getSalePrice(), p.getStockQuantity(),
                p.getMinStock(), p.getIsActive(),
                p.getCategory().getId(), p.getSupplier().getId(),
                LocalDateTime.now(), LocalDateTime.now()
        );
    }
}
