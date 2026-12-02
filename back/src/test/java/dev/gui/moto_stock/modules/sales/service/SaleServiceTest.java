package dev.gui.moto_stock.modules.sales.service;

import dev.gui.moto_stock.core.exception.BusinessRuleException;
import dev.gui.moto_stock.core.exception.ResourceNotFoundException;
import dev.gui.moto_stock.modules.catalog.entity.Product;
import dev.gui.moto_stock.modules.catalog.repository.ProductRepository;
import dev.gui.moto_stock.modules.inventory.service.StockMovementService;
import dev.gui.moto_stock.modules.partner.repository.CustomerRepository;
import dev.gui.moto_stock.modules.sales.dto.request.SaleDiscountRequest;
import dev.gui.moto_stock.modules.sales.ensurer.SaleEnsurer;
import dev.gui.moto_stock.modules.sales.entity.Sale;
import dev.gui.moto_stock.modules.sales.entity.SaleItem;
import dev.gui.moto_stock.modules.sales.mapper.SaleMapper;
import dev.gui.moto_stock.modules.sales.repository.SaleRepository;
import dev.gui.moto_stock.modules.user.ensurer.UserEnsurer;
import dev.gui.moto_stock.modules.user.entity.User;
import dev.gui.moto_stock.modules.user.entity.enums.AppRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SaleServiceTest {

    @Mock
    private SaleRepository saleRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private StockMovementService stockMovementService;

    @Mock
    private UserEnsurer userEnsurer;

    private SaleService saleService;

    @BeforeEach
    void setUp() {
        SaleMapper saleMapper = Mappers.getMapper(SaleMapper.class);
        SaleEnsurer saleEnsurer = new SaleEnsurer(saleRepository, customerRepository, productRepository);
        saleService = new SaleService(saleRepository, saleMapper, saleEnsurer, stockMovementService, userEnsurer);
    }

    @Test
    void applyDiscount_employeeAboveLimit_throwsBusinessRuleException() {
        Sale sale = buildSale(1L, 99L, true, new BigDecimal("100.00"), 2);
        User owner = User.builder().role(AppRole.EMPLOYEE).build();
        owner.setId(99L);
        when(saleRepository.findById(1L)).thenReturn(Optional.of(sale));
        when(userEnsurer.ensureUserExists(99L)).thenReturn(owner);

        assertThatThrownBy(() -> saleService.applyDiscount(
                1L,
                new SaleDiscountRequest(new BigDecimal("11.00")),
                AppRole.EMPLOYEE
        )).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void applyDiscount_nonExistentSale_throwsResourceNotFoundException() {
        when(saleRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> saleService.applyDiscount(
                999L,
                new SaleDiscountRequest(new BigDecimal("10.00")),
                AppRole.ADMIN
        )).isInstanceOf(ResourceNotFoundException.class);
    }

    private Sale buildSale(Long saleId, Long userId, boolean isActive, BigDecimal unitPrice, int quantity) {
        Product product = Product.builder()
                .name("Capacete")
                .salePrice(unitPrice)
                .build();
        product.setId(10L);

        BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        Sale sale = Sale.builder()
                .userId(userId)
                .totalAmount(subtotal)
                .isActive(isActive)
                .build();
        sale.setId(saleId);

        SaleItem item = SaleItem.builder()
                .product(product)
                .quantity(quantity)
                .unitPrice(unitPrice)
                .subTotal(subtotal)
                .build();
        sale.addItem(item);
        return sale;
    }
}
