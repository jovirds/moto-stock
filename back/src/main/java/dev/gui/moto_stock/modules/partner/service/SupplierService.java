package dev.gui.moto_stock.modules.partner.service;

import dev.gui.moto_stock.modules.partner.dto.request.SupplierRequest;
import dev.gui.moto_stock.modules.partner.dto.response.SupplierResponse;
import dev.gui.moto_stock.modules.partner.ensurer.SupplierEnsurer;
import dev.gui.moto_stock.modules.partner.entity.Supplier;
import dev.gui.moto_stock.modules.partner.mapper.SupplierMapper;
import dev.gui.moto_stock.modules.partner.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository supplierRepository;

    private final SupplierMapper supplierMapper;

    private final SupplierEnsurer supplierEnsurer;

    // POST
    @Transactional
    public SupplierResponse createSupplier(SupplierRequest supplierRequest) {

        supplierEnsurer.ensureCnpjNotExists(supplierRequest.cnpj());
        Supplier supplierToSave = supplierMapper.toEntity(supplierRequest);
        Supplier savedSupplier = supplierRepository.save(supplierToSave);

        return supplierMapper.toResponse(savedSupplier);
    }

    // GET
    public Page<SupplierResponse> listAllSuppliers(String search, Pageable pageable) {
        return supplierRepository.findAllBySearch(search.trim(), pageable).map(supplierMapper::toResponse);
    }

    public SupplierResponse listSupplierById(Long supplierId) {

        Supplier supplierById = supplierEnsurer.ensureSupplierExists(supplierId);
        return supplierMapper.toResponse(supplierById);
    }

    // UPDATE
    @Transactional
    public SupplierResponse updateSupplier(Long supplierId, SupplierRequest supplierRequest) {
        Supplier existingSupplier = supplierEnsurer.ensureSupplierExists(supplierId);


        supplierEnsurer.ensureCnpjAvailableForUpdate(supplierRequest.cnpj(), existingSupplier.getCnpj());


        supplierMapper.updateEntityFromRequest(existingSupplier, supplierRequest);
        Supplier updatedSupplier = supplierRepository.save(existingSupplier);

        return supplierMapper.toResponse(updatedSupplier);
    }

    // DELETE
    @Transactional
    public void deleteSupplier(Long supplierId) {

        Supplier existingSupplier = supplierEnsurer.ensureSupplierExists(supplierId);

        supplierEnsurer.ensureSupplierHasNoLinkedProducts(supplierId);

        supplierRepository.delete(existingSupplier);
    }
}
