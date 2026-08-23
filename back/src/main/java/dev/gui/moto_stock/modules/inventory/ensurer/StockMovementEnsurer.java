package dev.gui.moto_stock.modules.inventory.ensurer;

import dev.gui.moto_stock.core.exception.BusinessRuleException;
import dev.gui.moto_stock.core.exception.ResourceNotFoundException;
import dev.gui.moto_stock.modules.catalog.entity.Product;
import dev.gui.moto_stock.modules.catalog.repository.ProductRepository;
import dev.gui.moto_stock.modules.inventory.entity.StockMovement;
import dev.gui.moto_stock.modules.inventory.repository.StockMovementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StockMovementEnsurer {

    private final StockMovementRepository stockMovementRepository;

    private final ProductRepository productRepository;


    public void ensureSufficientStock(Integer currentStock, Integer quantityToExit) {
        if (currentStock < quantityToExit) {
            throw new BusinessRuleException("Estoque insuficiente. Quantidade atual: " + currentStock);
        }
    }

    public StockMovement ensureMovementExists(Long id) {
        return stockMovementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimentação não encontrada com o ID: " + id));
    }

    public Product ensureProductExists(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado com o ID: " + productId));
    }

    public Product ensureProductExistsForUpdate(Long productId) {
        return productRepository.findByIdForUpdate(productId)
            .orElseThrow(() -> new BusinessRuleException("Produto não encontrado"));
    }
}