package dev.gui.moto_stock.modules.inventory.controller;

import dev.gui.moto_stock.core.security.CustomUserDetails;
import dev.gui.moto_stock.modules.inventory.dto.request.StockMovementRequest;
import dev.gui.moto_stock.modules.inventory.dto.response.StockMovementResponse;
import dev.gui.moto_stock.modules.inventory.service.StockMovementService;
import dev.gui.moto_stock.core.config.PaginationConfig;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stock-movements")
@RequiredArgsConstructor
public class StockMovementController {

    private final StockMovementService stockMovementService;

    // POST
    @PostMapping
    public ResponseEntity<StockMovementResponse> createStockMovement(
            @RequestBody @Valid StockMovementRequest request,
            Authentication authentication) {

        StockMovementResponse response = stockMovementService.createStockMovement(
                request,
                getAuthenticatedUserId(authentication)
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET
    @GetMapping
    public ResponseEntity<Page<StockMovementResponse>> listAllMovements(
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(stockMovementService.listAllMovements(PaginationConfig.normalize(pageable)));
    }

    // GET
    @GetMapping("/{id}")
    public ResponseEntity<StockMovementResponse> findMovementById(@PathVariable("id") Long id) {

        StockMovementResponse response = stockMovementService.findMovementById(id);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<Page<StockMovementResponse>> listMovementsByProduct(
            @PathVariable("productId") Long productId,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(stockMovementService.listMovementsByProduct(
                productId, PaginationConfig.normalize(pageable)));
    }

    private Long getAuthenticatedUserId(Authentication authentication) {
        Object principal = authentication.getPrincipal();

        if (principal instanceof CustomUserDetails userDetails) {
            return userDetails.getUser().getId();
        }

        throw new IllegalStateException("Usuário autenticado não encontrado.");
    }
}
