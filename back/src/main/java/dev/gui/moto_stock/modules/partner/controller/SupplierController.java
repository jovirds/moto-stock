package dev.gui.moto_stock.modules.partner.controller;

import dev.gui.moto_stock.modules.partner.dto.request.SupplierRequest;
import dev.gui.moto_stock.modules.partner.dto.response.SupplierResponse;
import dev.gui.moto_stock.modules.partner.service.SupplierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/suppliers")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService supplierService;

    // POST
    @PostMapping
    public ResponseEntity<SupplierResponse> createSupplier(@RequestBody @Valid SupplierRequest supplierRequest){
        SupplierResponse newSupplier = supplierService.createSupplier(supplierRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(newSupplier);
    }

    // GET
    @GetMapping
    public ResponseEntity<List<SupplierResponse>> listAllSuppliers(){
        List<SupplierResponse> listAllSuppliers = supplierService.listAllSuppliers();
        return ResponseEntity.ok(listAllSuppliers);
    }

    @GetMapping("/{supplierId}")
    public ResponseEntity<SupplierResponse> listSupplierById(@PathVariable("supplierId") Long supplierId){
        SupplierResponse supplierById = supplierService.listSupplierById(supplierId);
        return ResponseEntity.ok(supplierById);
    }

    // UPDATE
    @PutMapping("/{supplierId}")
    public ResponseEntity<SupplierResponse> updateSupplier(
            @PathVariable("supplierId") Long supplierId,
            @RequestBody @Valid SupplierRequest supplierRequest){

        SupplierResponse updatedSupplier = supplierService.updateSupplier(supplierId, supplierRequest);
        return ResponseEntity.ok(updatedSupplier);
    }

    // DELETE
    @DeleteMapping("/{supplierId}")
    public ResponseEntity<Void> deleteSupplier(@PathVariable("supplierId") Long supplierId){
        supplierService.deleteSupplier(supplierId);
        return ResponseEntity.noContent().build();
    }
}