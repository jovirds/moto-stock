package dev.gui.moto_stock.modules.partner.ensurer;

import dev.gui.moto_stock.core.exception.BusinessRuleException;
import dev.gui.moto_stock.core.exception.ResourceNotFoundException;
import dev.gui.moto_stock.modules.partner.entity.Supplier;
import dev.gui.moto_stock.modules.partner.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SupplierEnsurer {

    private final SupplierRepository supplierRepository;


    public void ensureCnpjNotExists(String cnpj) {
        if (supplierRepository.findByCnpj(cnpj).isPresent()) {
            throw new BusinessRuleException("Já existe um fornecedor cadastrado com o CNPJ: " + cnpj);
        }
    }

    public void ensureCnpjAvailableForUpdate(String newCnpj, String existingCnpj) {
        if (!existingCnpj.equals(newCnpj) && supplierRepository.findByCnpj(newCnpj).isPresent()) {
            throw new BusinessRuleException("Já existe outro fornecedor cadastrado com o CNPJ: " + newCnpj);
        }
    }


    public Supplier ensureSupplierExists(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fornecedor não encontrado com o ID: " + id));
    }
}
