package dev.gui.moto_stock.modules.sales.controller;

import dev.gui.moto_stock.modules.sales.dto.request.SaleRequest;
import dev.gui.moto_stock.modules.sales.dto.response.SaleResponse;
import dev.gui.moto_stock.modules.sales.service.SaleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sales")
@RequiredArgsConstructor
public class SaleController {


    private final SaleService saleService;


    // POST
    @PostMapping
    public ResponseEntity<SaleResponse> createSale(@RequestBody @Valid SaleRequest saleRequest){

        SaleResponse sale = saleService.createSale(saleRequest);

        return ResponseEntity.status(HttpStatus.CREATED).body(sale);
    }

    // GET
    @GetMapping("/{id}")
    public ResponseEntity<SaleResponse> findSaleById(@PathVariable("id") Long id){

        SaleResponse saleById = saleService.findSaleById(id);

        return ResponseEntity.ok(saleById);
    }

    @GetMapping
    public ResponseEntity<List<SaleResponse>> listAllSales(){

        List<SaleResponse> sales = saleService.listAllSales();

        return ResponseEntity.ok(sales);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<SaleResponse>> listSalesByCustomer(@PathVariable("customerId") Long customerId){

        List<SaleResponse> sales = saleService.listSalesByCustomer(customerId);

        return ResponseEntity.ok(sales);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<SaleResponse>> listSalesByUser(@PathVariable("userId") Long userId){

        List<SaleResponse> sales = saleService.listSalesByUser(userId);

        return ResponseEntity.ok(sales);
    }

    // PATCH
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Void> cancelSale(
            @PathVariable("id") Long id,
            @RequestParam("userId") Long userId 
    ) {

        saleService.cancelSale(id, userId);

        return ResponseEntity.noContent().build();
    }

}