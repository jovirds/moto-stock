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
