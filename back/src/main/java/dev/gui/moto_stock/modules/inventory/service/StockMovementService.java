package dev.gui.moto_stock.modules.inventory.service;

import dev.gui.moto_stock.core.exception.BusinessRuleException;
import dev.gui.moto_stock.core.exception.ResourceNotFoundException;

import dev.gui.moto_stock.modules.catalog.repository.ProductRepository;
import dev.gui.moto_stock.modules.inventory.dto.request.StockMovementRequest;
import dev.gui.moto_stock.modules.inventory.dto.response.StockMovementResponse;
import dev.gui.moto_stock.modules.inventory.entity.enums.MovementType;
import dev.gui.moto_stock.modules.inventory.mapper.StockMovementMapper;
import dev.gui.moto_stock.modules.inventory.repository.StockMovementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StockMovementService {


    private final StockMovementRepository stockMovementRepository;

    private final StockMovementMapper stockMovementMapper;

    private final ProductRepository productRepository;


    //POST
    @Transactional
    public StockMovementResponse createStockMovement(StockMovementRequest stockMovementRequest){

        var product = productRepository.findById(stockMovementRequest.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado com o ID: "+ stockMovementRequest.productId()));

        if (stockMovementRequest.movementType() == MovementType.ENTRY) {

            product.setStockQuantity(product.getStockQuantity() + stockMovementRequest.quantity());

        } else if (stockMovementRequest.movementType() == MovementType.EXIT) {

            if (product.getStockQuantity() < stockMovementRequest.quantity()) {
                throw new BusinessRuleException("Estoque insuficiente. Quantidade atual: " + product.getStockQuantity());
            }

            product.setStockQuantity(product.getStockQuantity() - stockMovementRequest.quantity());
        }

        productRepository.save(product);

        var toSaveStockMovement = stockMovementMapper.toEntity(stockMovementRequest, product);
        var stockMovement = stockMovementRepository.save(toSaveStockMovement);

        return stockMovementMapper.toResponse(stockMovement);
    }

    //GET
    public List<StockMovementResponse> listAllMovements(){

        return stockMovementRepository.findAll()
                .stream()
                .map(stockMovementMapper::toResponse)
                .toList();
    }

    public StockMovementResponse findMovementById(Long id){

        var stockMovementById = stockMovementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimentação não encontrada"));

        return stockMovementMapper.toResponse(stockMovementById);
    }

    public List<StockMovementResponse> listMovementsByProduct(Long productId){

        return stockMovementRepository.findByProductId(productId)
                .stream()
                .map(stockMovementMapper::toResponse)
                .toList();
    }




}
