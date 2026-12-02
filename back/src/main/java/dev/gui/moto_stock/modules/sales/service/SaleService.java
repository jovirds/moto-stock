package dev.gui.moto_stock.modules.sales.service;

import dev.gui.moto_stock.modules.catalog.entity.Product;
import dev.gui.moto_stock.modules.inventory.dto.request.StockMovementRequest;
import dev.gui.moto_stock.modules.inventory.entity.enums.MovementType;
import dev.gui.moto_stock.modules.inventory.service.StockMovementService;
import dev.gui.moto_stock.modules.partner.entity.Customer;
import dev.gui.moto_stock.modules.sales.dto.request.SaleDiscountRequest;
import dev.gui.moto_stock.modules.sales.dto.request.SaleItemRequest;
import dev.gui.moto_stock.modules.sales.dto.request.SaleRequest;
import dev.gui.moto_stock.modules.sales.dto.response.SaleResponse;
import dev.gui.moto_stock.modules.sales.ensurer.SaleEnsurer;
import dev.gui.moto_stock.modules.sales.entity.Sale;
import dev.gui.moto_stock.modules.sales.entity.SaleItem;
import dev.gui.moto_stock.modules.sales.mapper.SaleMapper;
import dev.gui.moto_stock.modules.sales.repository.SaleRepository;
import dev.gui.moto_stock.modules.user.ensurer.UserEnsurer;
import dev.gui.moto_stock.modules.user.entity.User;
import dev.gui.moto_stock.modules.user.entity.enums.AppRole;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class SaleService {

    private final SaleRepository saleRepository;

    private final SaleMapper saleMapper;

    private final SaleEnsurer saleEnsurer;

    private final StockMovementService stockMovementService;

    private final UserEnsurer userEnsurer;

    // POST
    @Transactional
    public SaleResponse createSale(SaleRequest saleRequest, Long authenticatedUserId) {

        Customer customer = null;
        if (saleRequest.customerId() != null) {
            customer = saleEnsurer.ensureCustomerExists(saleRequest.customerId());
        }

        Sale sale = saleMapper.toEntity(saleRequest, customer, authenticatedUserId);
        sale.setIsActive(true);

        if (sale.getTotalAmount() == null) {
            sale.setTotalAmount(BigDecimal.ZERO);
        }

        for (SaleItemRequest itemRequest : saleRequest.items()) {

            Product product = saleEnsurer.ensureProductExists(itemRequest.productId());
            saleEnsurer.ensureProductIsActive(product);

            StockMovementRequest movementRequest = new StockMovementRequest(
                    product.getId(),
                    MovementType.EXIT,
                    itemRequest.quantity(),
                    "Saída gerada pela venda",
                    authenticatedUserId
            );

            stockMovementService.createStockMovement(movementRequest);

            SaleItem saleItem = saleMapper.toItemEntity(itemRequest, product);

            BigDecimal subTotal = saleItem.getUnitPrice()
                    .multiply(BigDecimal.valueOf(saleItem.getQuantity()));

            saleItem.setSubTotal(subTotal);

            sale.setTotalAmount(sale.getTotalAmount().add(subTotal));
            sale.addItem(saleItem);
        }

        Sale savedSale = saleRepository.save(sale);
        return saleMapper.toResponse(savedSale);
    }

    // GET
    public SaleResponse findSaleById(Long id) {
        Sale sale = saleEnsurer.ensureSaleExists(id);
        return saleMapper.toResponse(sale);
    }

    @Transactional(readOnly = true)
    public Page<SaleResponse> listAllSales(Pageable pageable) {
        return saleRepository.findAll(pageable).map(saleMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<SaleResponse> listSalesByCustomer(Long customerId, Pageable pageable) {

        saleEnsurer.ensureCustomerExists(customerId);

        return saleRepository.findByCustomerId(customerId, pageable).map(saleMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<SaleResponse> listSalesByUser(Long userId, Pageable pageable) {
        return saleRepository.findByUserId(userId, pageable).map(saleMapper::toResponse);
    }

    @Transactional
    public void cancelSale(Long saleId, Long userId) {

        Sale sale = saleEnsurer.ensureSaleExists(saleId);

        saleEnsurer.ensureSaleIsActive(sale);

        for (SaleItem item : sale.getItems()) {
            StockMovementRequest refundMovement = new StockMovementRequest(
                    item.getProduct().getId(),
                    MovementType.ENTRY,
                    item.getQuantity(),
                    "Estorno por cancelamento da Venda #" + sale.getId(),
                    userId
            );

            stockMovementService.createStockMovement(refundMovement);
        }

        sale.setIsActive(false);
        saleRepository.save(sale);
    }

    @Transactional
    public SaleResponse applyDiscount(Long saleId, SaleDiscountRequest request, AppRole authenticatedUserRole) {
        Sale sale = saleEnsurer.ensureSaleExists(saleId);

        User saleOwner = userEnsurer.ensureUserExists(sale.getUserId());
        saleEnsurer.ensureDiscountWithinRoleLimit(request.percentage(), saleOwner.getRole());

        BigDecimal subtotal = sale.getItems().stream()
                .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal discountAmount = subtotal
                .multiply(request.percentage())
                .setScale(2, RoundingMode.HALF_UP);

        sale.setDiscountPercentage(request.percentage());
        sale.setDiscountAmount(discountAmount);
        sale.setTotalAmount(subtotal.subtract(discountAmount));

        Sale savedSale = saleRepository.save(sale);
        return saleMapper.toResponse(savedSale);
    }
}
