package dev.gui.moto_stock.modules.inventory.controller;

import dev.gui.moto_stock.modules.inventory.dto.request.StockMovementRequest;
import dev.gui.moto_stock.modules.inventory.dto.response.StockMovementResponse;
import dev.gui.moto_stock.modules.inventory.service.StockMovementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stock-movements")
@RequiredArgsConstructor
public class StockMovementController {

    private final StockMovementService stockMovementService;

    // POST
    @PostMapping
    public ResponseEntity<StockMovementResponse> createStockMovement(@RequestBody @Valid StockMovementRequest request) {

        StockMovementResponse response = stockMovementService.createStockMovement(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET
    @GetMapping
    public ResponseEntity<List<StockMovementResponse>> listAllMovements() {

        List<StockMovementResponse> responses = stockMovementService.listAllMovements();

        return ResponseEntity.ok(responses);
    }

    // GET
    @GetMapping("/{id}")
    public ResponseEntity<StockMovementResponse> findMovementById(@PathVariable("id") Long id) {

        StockMovementResponse response = stockMovementService.findMovementById(id);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<StockMovementResponse>> listMovementsByProduct(@PathVariable("productId") Long productId) {

        List<StockMovementResponse> responses = stockMovementService.listMovementsByProduct(productId);

        return ResponseEntity.ok(responses);
    }
}