package dev.gui.moto_stock.modules.sales.controller;

import dev.gui.moto_stock.core.security.CustomUserDetails;
import dev.gui.moto_stock.modules.sales.dto.request.SaleRequest;
import dev.gui.moto_stock.modules.sales.dto.response.SaleResponse;
import dev.gui.moto_stock.modules.sales.service.SaleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sales")
@RequiredArgsConstructor
public class SaleController {

    private final SaleService saleService;

    @PostMapping
    public ResponseEntity<SaleResponse> createSale(
            @RequestBody @Valid SaleRequest saleRequest,
            Authentication authentication
    ) {
        SaleResponse sale = saleService.createSale(saleRequest, getAuthenticatedUserId(authentication));

        return ResponseEntity.status(HttpStatus.CREATED).body(sale);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SaleResponse> findSaleById(@PathVariable("id") Long id) {
        SaleResponse saleById = saleService.findSaleById(id);

        return ResponseEntity.ok(saleById);
    }

    @GetMapping
    public ResponseEntity<List<SaleResponse>> listAllSales() {
        List<SaleResponse> sales = saleService.listAllSales();

        return ResponseEntity.ok(sales);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<SaleResponse>> listSalesByCustomer(
            @PathVariable("customerId") Long customerId
    ) {
        List<SaleResponse> sales = saleService.listSalesByCustomer(customerId);

        return ResponseEntity.ok(sales);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<SaleResponse>> listSalesByUser(
            @PathVariable("userId") Long userId
    ) {
        List<SaleResponse> sales = saleService.listSalesByUser(userId);

        return ResponseEntity.ok(sales);
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Void> cancelSale(
            @PathVariable("id") Long id,
            Authentication authentication
    ) {
        saleService.cancelSale(id, getAuthenticatedUserId(authentication));

        return ResponseEntity.noContent().build();
    }

    private Long getAuthenticatedUserId(Authentication authentication) {
        Object principal = authentication.getPrincipal();

        if (principal instanceof CustomUserDetails userDetails) {
            return userDetails.getUser().getId();
        }

        throw new IllegalStateException("Usuário autenticado não encontrado.");
    }
}
