package dev.gui.moto_stock.modules.sales.service;

import dev.gui.moto_stock.core.exception.BusinessRuleException;
import dev.gui.moto_stock.core.exception.ResourceNotFoundException;
import dev.gui.moto_stock.modules.catalog.entity.Product;
import dev.gui.moto_stock.modules.catalog.repository.ProductRepository;
import dev.gui.moto_stock.modules.inventory.service.StockMovementService;
import dev.gui.moto_stock.modules.partner.repository.CustomerRepository;
import dev.gui.moto_stock.modules.sales.dto.request.SaleDiscountRequest;
import dev.gui.moto_stock.modules.sales.dto.response.SaleResponse;
import dev.gui.moto_stock.modules.sales.ensurer.SaleEnsurer;
import dev.gui.moto_stock.modules.sales.entity.Sale;
import dev.gui.moto_stock.modules.sales.entity.SaleItem;
import dev.gui.moto_stock.modules.sales.mapper.SaleMapper;
import dev.gui.moto_stock.modules.sales.repository.SaleRepository;
import dev.gui.moto_stock.modules.user.entity.enums.AppRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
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

    private SaleService saleService;

    @BeforeEach
    void setUp() {
        SaleMapper saleMapper = Mappers.getMapper(SaleMapper.class);
        SaleEnsurer saleEnsurer = new SaleEnsurer(saleRepository, customerRepository, productRepository);
        saleService = new SaleService(saleRepository, saleMapper, saleEnsurer, stockMovementService);
    }

    @Test
    void applyDiscount_employeeWithinLimit_calculatesDiscountAndTotalWithoutTouchingStock() {
        Sale sale = buildSale(1L, 99L, true, new BigDecimal("100.00"), 2);
        when(saleRepository.findById(1L)).thenReturn(Optional.of(sale));
        when(saleRepository.save(any(Sale.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SaleResponse response = saleService.applyDiscount(
                1L,
                new SaleDiscountRequest(new BigDecimal("10.00")),
                AppRole.EMPLOYEE
        );

        assertThat(response.discountPercentage()).isEqualByComparingTo("10.00");
        assertThat(response.discountAmount()).isEqualByComparingTo("20.00");
        assertThat(response.totalAmount()).isEqualByComparingTo("180.00");
        verifyNoInteractions(stockMovementService);
    }

    @Test
    void applyDiscount_employeeAboveLimit_throwsBusinessRuleException() {
        Sale sale = buildSale(1L, 99L, true, new BigDecimal("100.00"), 2);
        when(saleRepository.findById(1L)).thenReturn(Optional.of(sale));

        assertThatThrownBy(() -> saleService.applyDiscount(
                1L,
                new SaleDiscountRequest(new BigDecimal("11.00")),
                AppRole.EMPLOYEE
        )).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void applyDiscount_managerAtLimitAndAboveLimit_behavesAsExpected() {
        Sale sale = buildSale(1L, 99L, true, new BigDecimal("100.00"), 2);
        when(saleRepository.findById(1L)).thenReturn(Optional.of(sale));
        when(saleRepository.save(any(Sale.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SaleResponse ok = saleService.applyDiscount(
                1L,
                new SaleDiscountRequest(new BigDecimal("30.00")),
                AppRole.MANAGER
        );

        assertThat(ok.discountPercentage()).isEqualByComparingTo("30.00");
        assertThat(ok.discountAmount()).isEqualByComparingTo("60.00");
        assertThat(ok.totalAmount()).isEqualByComparingTo("140.00");

        assertThatThrownBy(() -> saleService.applyDiscount(
                1L,
                new SaleDiscountRequest(new BigDecimal("31.00")),
                AppRole.MANAGER
        )).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void applyDiscount_adminFullDiscount_setsTotalToZero() {
        Sale sale = buildSale(1L, 99L, true, new BigDecimal("100.00"), 2);
        when(saleRepository.findById(1L)).thenReturn(Optional.of(sale));
        when(saleRepository.save(any(Sale.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SaleResponse response = saleService.applyDiscount(
                1L,
                new SaleDiscountRequest(new BigDecimal("100.00")),
                AppRole.ADMIN
        );

        assertThat(response.discountPercentage()).isEqualByComparingTo("100.00");
        assertThat(response.discountAmount()).isEqualByComparingTo("200.00");
        assertThat(response.totalAmount()).isEqualByComparingTo("0.00");
    }

    @Test
    void applyDiscount_saleCreatedByAdminButAppliedByEmployeeAboveEmployeeLimit_fails() {
        Long adminCreatorId = 1L;
        Sale sale = buildSale(1L, adminCreatorId, true, new BigDecimal("100.00"), 2);
        when(saleRepository.findById(1L)).thenReturn(Optional.of(sale));

        assertThatThrownBy(() -> saleService.applyDiscount(
                1L,
                new SaleDiscountRequest(new BigDecimal("50.00")),
                AppRole.EMPLOYEE
        )).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void applyDiscount_reapplyingDiscountReplacesPreviousInsteadOfAccumulating() {
        Sale sale = buildSale(1L, 1L, true, new BigDecimal("100.00"), 2);
        when(saleRepository.findById(1L)).thenReturn(Optional.of(sale));
        when(saleRepository.save(any(Sale.class))).thenAnswer(invocation -> invocation.getArgument(0));

        saleService.applyDiscount(1L, new SaleDiscountRequest(new BigDecimal("10.00")), AppRole.MANAGER);
        SaleResponse second = saleService.applyDiscount(1L, new SaleDiscountRequest(new BigDecimal("20.00")), AppRole.MANAGER);

        assertThat(second.discountPercentage()).isEqualByComparingTo("20.00");
        assertThat(second.discountAmount()).isEqualByComparingTo("40.00");
        assertThat(second.totalAmount()).isEqualByComparingTo("160.00");
    }

    @Test
    void applyDiscount_cancelledSale_throwsBusinessRuleException() {
        Sale sale = buildSale(1L, 1L, false, new BigDecimal("100.00"), 2);
        when(saleRepository.findById(1L)).thenReturn(Optional.of(sale));

        assertThatThrownBy(() -> saleService.applyDiscount(
                1L,
                new SaleDiscountRequest(new BigDecimal("10.00")),
                AppRole.ADMIN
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
