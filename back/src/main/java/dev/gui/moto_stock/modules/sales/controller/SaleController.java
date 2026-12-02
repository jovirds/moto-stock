package dev.gui.moto_stock.modules.sales.controller;

import dev.gui.moto_stock.core.security.CustomUserDetails;
import dev.gui.moto_stock.modules.sales.dto.request.SaleDiscountRequest;
import dev.gui.moto_stock.modules.sales.dto.request.SaleRequest;
import dev.gui.moto_stock.modules.sales.dto.response.SaleResponse;
import dev.gui.moto_stock.modules.sales.service.SaleService;
import dev.gui.moto_stock.modules.user.entity.User;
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
    public ResponseEntity<Page<SaleResponse>> listAllSales(
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(saleService.listAllSales(PaginationConfig.normalize(pageable)));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<Page<SaleResponse>> listSalesByCustomer(
            @PathVariable("customerId") Long customerId,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(saleService.listSalesByCustomer(customerId, PaginationConfig.normalize(pageable)));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<SaleResponse>> listSalesByUser(
            @PathVariable("userId") Long userId,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(saleService.listSalesByUser(userId, PaginationConfig.normalize(pageable)));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Void> cancelSale(
            @PathVariable("id") Long id,
            Authentication authentication
    ) {
        saleService.cancelSale(id, getAuthenticatedUser(authentication).getId());

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/discount")
    public ResponseEntity<SaleResponse> applyDiscount(
            @PathVariable("id") Long id,
            @RequestBody @Valid SaleDiscountRequest request,
            Authentication authentication
    ) {
        SaleResponse sale = saleService.applyDiscount(id, request, getAuthenticatedUser(authentication).getRole());

        return ResponseEntity.ok(sale);
    }

    private Long getAuthenticatedUserId(Authentication authentication) {
        return getAuthenticatedUser(authentication).getId();
    }

    private User getAuthenticatedUser(Authentication authentication) {
        Object principal = authentication.getPrincipal();

        if (principal instanceof CustomUserDetails userDetails) {
            return userDetails.getUser();
        }

        throw new IllegalStateException("Usuário autenticado não encontrado.");
    }
}
