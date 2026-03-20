package dev.gui.moto_stock.modules.sales.service;

import dev.gui.moto_stock.core.exception.ResourceNotFoundException;
import dev.gui.moto_stock.modules.catalog.entity.Product;
import dev.gui.moto_stock.modules.catalog.repository.ProductRepository;
import dev.gui.moto_stock.modules.inventory.dto.request.StockMovementRequest;
import dev.gui.moto_stock.modules.inventory.entity.enums.MovementType;
import dev.gui.moto_stock.modules.inventory.service.StockMovementService;
import dev.gui.moto_stock.modules.partner.entity.Customer;
import dev.gui.moto_stock.modules.partner.repository.CustomerRepository;
import dev.gui.moto_stock.modules.sales.dto.request.SaleItemRequest;
import dev.gui.moto_stock.modules.sales.dto.request.SaleRequest;
import dev.gui.moto_stock.modules.sales.dto.response.SaleResponse;
import dev.gui.moto_stock.modules.sales.entity.Sale;
import dev.gui.moto_stock.modules.sales.entity.SaleItem;
import dev.gui.moto_stock.modules.sales.mapper.SaleMapper;
import dev.gui.moto_stock.modules.sales.repository.SaleItemRepository;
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
    private final SaleItemRepository saleItemRepository;
    private final SaleMapper saleMapper;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final StockMovementService stockMovementService;

    @Transactional
    public SaleResponse createSale(SaleRequest saleRequest) {
        Customer customer = null;
        if (saleRequest.customerId() != null) {
            customer = customerRepository.findById(saleRequest.customerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com o ID: " + saleRequest.customerId()));
        }

        Sale sale = saleMapper.toEntity(saleRequest, customer);
        sale.setIsActive(true);

        for (SaleItemRequest itemRequest : saleRequest.items()) {
            Product product = productRepository.findById(itemRequest.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado com o ID: " + itemRequest.productId()));

            StockMovementRequest movementRequest = new StockMovementRequest(
                    product.getId(),
                    MovementType.EXIT,
                    itemRequest.quantity(),
                    "Saída gerada pela venda",
                    saleRequest.userId()
            );
            stockMovementService.createStockMovement(movementRequest);

            SaleItem saleItem = saleMapper.toItemEntity(itemRequest, product);

            BigDecimal subTotal = saleItem.getUnitPrice().multiply(BigDecimal.valueOf(saleItem.getQuantity()));
            sale.setTotalAmount(sale.getTotalAmount().add(subTotal));

            sale.addItem(saleItem);
        }

        Sale savedSale = saleRepository.save(sale);
        return saleMapper.toResponse(savedSale);
    }

    public SaleResponse findSaleById(Long id) {
        Sale saleById = saleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venda não encontrada com o ID: " + id));

        return saleMapper.toResponse(saleById);
    }

    public List<SaleResponse> listAllSales() {
        return saleRepository.findAll()
                .stream()
                .map(saleMapper::toResponse)
                .toList();
    }

    public List<SaleResponse> listSalesByCustomer(Long customerId) {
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
        Sale sale = saleRepository.findById(saleId)
                .orElseThrow(() -> new ResourceNotFoundException("Venda não encontrada com o ID: " + saleId));

        if (!sale.getIsActive()) {
            throw new IllegalArgumentException("Esta venda já encontra-se cancelada.");
        }

        for (SaleItem item : sale.getItems()) {
            StockMovementRequest refundMovement = new StockMovementRequest(
                    item.getProduct().getId(),
                    MovementType.ENTRY, // ou IN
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