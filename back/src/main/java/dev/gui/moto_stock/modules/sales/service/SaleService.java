package dev.gui.moto_stock.modules.sales.service;

import dev.gui.moto_stock.modules.catalog.entity.Product;
import dev.gui.moto_stock.modules.inventory.dto.request.StockMovementRequest;
import dev.gui.moto_stock.modules.inventory.entity.enums.MovementType;
import dev.gui.moto_stock.modules.inventory.service.StockMovementService;
import dev.gui.moto_stock.modules.partner.entity.Customer;
import dev.gui.moto_stock.modules.sales.dto.request.SaleItemRequest;
import dev.gui.moto_stock.modules.sales.dto.request.SaleRequest;
import dev.gui.moto_stock.modules.sales.dto.response.SaleResponse;
import dev.gui.moto_stock.modules.sales.ensurer.SaleEnsurer;
import dev.gui.moto_stock.modules.sales.entity.Sale;
import dev.gui.moto_stock.modules.sales.entity.SaleItem;
import dev.gui.moto_stock.modules.sales.mapper.SaleMapper;
import dev.gui.moto_stock.modules.sales.repository.SaleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SaleService {

    private final SaleRepository saleRepository;

    private final SaleMapper saleMapper;

    private final SaleEnsurer saleEnsurer;

    private final StockMovementService stockMovementService;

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

    public List<SaleResponse> listAllSales() {
        return saleRepository.findAll()
                .stream()
                .map(saleMapper::toResponse)
                .toList();
    }

    public List<SaleResponse> listSalesByCustomer(Long customerId) {

        saleEnsurer.ensureCustomerExists(customerId);

        return saleRepository.findByCustomerId(customerId)
                .stream()
                .map(saleMapper::toResponse)
                .toList();
    }

    public List<SaleResponse> listSalesByUser(Long userId) {
        return saleRepository.findByUserId(userId)
                .stream()
                .map(saleMapper::toResponse)
                .toList();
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
}
