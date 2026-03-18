package dev.gui.moto_stock.modules.partner.service;

import dev.gui.moto_stock.modules.partner.dto.request.SupplierRequest;
import dev.gui.moto_stock.modules.partner.dto.response.SupplierResponse;
import dev.gui.moto_stock.modules.partner.entity.Supplier;
import dev.gui.moto_stock.modules.partner.mapper.SupplierMapper;
import dev.gui.moto_stock.modules.partner.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SupplierService {


    private final SupplierRepository supplierRepository;

    private final SupplierMapper supplierMapper;


    //POST
    @Transactional
    public SupplierResponse createSupplier(SupplierRequest supplierRequest){

        if (supplierRepository.findByCnpj(supplierRequest.cnpj()).isPresent()) {
            throw new IllegalArgumentException("Já existe um fornecedor cadastrado com o CNPJ: " + supplierRequest.cnpj());
        }


        Supplier supplierToSave = supplierMapper.toEntity(supplierRequest);

        Supplier savedSupplier = supplierRepository.save(supplierToSave);

        return supplierMapper.toResponse(savedSupplier);
    }

    //GET
    public List<SupplierResponse> listAllSuppliers(){

       return supplierRepository.findAll()
               .stream()
               .map(supplierMapper::toResponse)
               .toList();

    }

    public SupplierResponse listSupplierById(Long supplierId){


        Supplier supplierById = supplierRepository.findById(supplierId)
                .orElseThrow(() -> new RuntimeException("Fornecedor não encontrado com o ID: "+ supplierId));

        return supplierMapper.toResponse(supplierById);
    }

    // UPDATE
    @Transactional
    public SupplierResponse updateSupplier(Long supplierId, SupplierRequest supplierRequest){

        Supplier existingSupplier = supplierRepository.findById(supplierId)
                .orElseThrow(() -> new RuntimeException("Fornecedor não encontrado com o ID: "+ supplierId));

        if (!existingSupplier.getCnpj().equals(supplierRequest.cnpj()) &&
                supplierRepository.findByCnpj(supplierRequest.cnpj()).isPresent()) {
            throw new IllegalArgumentException("Já existe outro fornecedor cadastrado com o CNPJ: " + supplierRequest.cnpj());
        }

        supplierMapper.updateEntityFromRequest(existingSupplier, supplierRequest);

        Supplier updatedSupplier = supplierRepository.save(existingSupplier);

        return supplierMapper.toResponse(updatedSupplier);
    }

    // DELETE
    @Transactional
    public void deleteSupplier(Long supplierId){

        Supplier existingSupplier = supplierRepository.findById(supplierId)
                .orElseThrow(() -> new RuntimeException("Fornecedor não encontrado com o ID: "+ supplierId));

        supplierRepository.delete(existingSupplier);
    }
}
