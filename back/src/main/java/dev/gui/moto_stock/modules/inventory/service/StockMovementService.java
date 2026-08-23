package dev.gui.moto_stock.modules.inventory.service;

import dev.gui.moto_stock.core.exception.BusinessRuleException;
import dev.gui.moto_stock.modules.catalog.entity.Product;
import dev.gui.moto_stock.modules.catalog.repository.ProductRepository;
import dev.gui.moto_stock.modules.inventory.dto.request.StockMovementRequest;
import dev.gui.moto_stock.modules.inventory.dto.response.StockMovementResponse;
import dev.gui.moto_stock.modules.inventory.ensurer.StockMovementEnsurer;
import dev.gui.moto_stock.modules.inventory.entity.StockMovement;
import dev.gui.moto_stock.modules.inventory.entity.enums.MovementType;
import dev.gui.moto_stock.modules.inventory.mapper.StockMovementMapper;
import dev.gui.moto_stock.modules.inventory.repository.StockMovementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
public class StockMovementService {

    private final StockMovementRepository stockMovementRepository;

    private final ProductRepository productRepository;

    private final StockMovementMapper stockMovementMapper;

    private final StockMovementEnsurer stockMovementEnsurer;

    // POST
    @Transactional
    public StockMovementResponse createStockMovement(StockMovementRequest request) {
        return createStockMovement(request, request.userId());
    }

    @Transactional
    public StockMovementResponse createStockMovement(StockMovementRequest request, Long userId) {

        if (userId == null) {
            throw new BusinessRuleException("Usuário responsável pela movimentação é obrigatório.");
        }

        Product product = stockMovementEnsurer.ensureProductExistsForUpdate(request.productId());

        if (request.movementType() == MovementType.ENTRY) {
        product.setStockQuantity(product.getStockQuantity() + request.quantity());

        } else if (request.movementType() == MovementType.EXIT) {
            stockMovementEnsurer.ensureSufficientStock(product.getStockQuantity(), request.quantity());
            product.setStockQuantity(product.getStockQuantity() - request.quantity());

        } else {
            throw new BusinessRuleException("Tipo de movimentação de estoque não suportado: " + request.movementType());
        }

        productRepository.save(product);

        StockMovement toSaveStockMovement = stockMovementMapper.toEntity(request, product);
        toSaveStockMovement.setUserId(userId);
        StockMovement savedStockMovement = stockMovementRepository.save(toSaveStockMovement);

        return stockMovementMapper.toResponse(savedStockMovement);
    }

    // GET
    @Transactional(readOnly = true)
    public Page<StockMovementResponse> listAllMovements(Pageable pageable) {
        return stockMovementRepository.findAll(pageable).map(stockMovementMapper::toResponse);
    }

    public StockMovementResponse findMovementById(Long id) {

        StockMovement stockMovement = stockMovementEnsurer.ensureMovementExists(id);

        return stockMovementMapper.toResponse(stockMovement);
    }

    @Transactional(readOnly = true)
    public Page<StockMovementResponse> listMovementsByProduct(Long productId, Pageable pageable) {

        stockMovementEnsurer.ensureProductExists(productId);

        return stockMovementRepository.findByProductId(productId, pageable).map(stockMovementMapper::toResponse);
    }
}
