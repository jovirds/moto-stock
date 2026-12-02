package dev.gui.moto_stock.modules.sales.ensurer;

import dev.gui.moto_stock.core.exception.BusinessRuleException;
import dev.gui.moto_stock.core.exception.ResourceNotFoundException;
import dev.gui.moto_stock.modules.catalog.entity.Product;
import dev.gui.moto_stock.modules.catalog.repository.ProductRepository;
import dev.gui.moto_stock.modules.partner.entity.Customer;
import dev.gui.moto_stock.modules.partner.repository.CustomerRepository;
import dev.gui.moto_stock.modules.sales.entity.Sale;
import dev.gui.moto_stock.modules.sales.repository.SaleRepository;
import dev.gui.moto_stock.modules.user.entity.enums.AppRole;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class SaleEnsurer {

    private final SaleRepository saleRepository;

    private final CustomerRepository customerRepository;

    private final ProductRepository productRepository;


    public void ensureSaleIsActive(Sale sale) {
        if (!sale.getIsActive()) {
            throw new BusinessRuleException("Esta venda já encontra-se cancelada.");
        }
    }

    public void ensureDiscountWithinRoleLimit(BigDecimal percentage, AppRole role) {
        if (role == null || percentage.compareTo(role.getMaxDiscountPercentage()) > 0) {
            throw new BusinessRuleException("Percentual de desconto excede o limite permitido para o seu perfil.");
        }
    }

    public void ensureProductIsActive(Product product) {
        if (!product.getIsActive()) {
            throw new BusinessRuleException("Produto inativo não pode ser vendido.");
        }
    }

    public Sale ensureSaleExists(Long id) {
        return saleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venda não encontrada com o ID: " + id));
    }

    public Customer ensureCustomerExists(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com o ID: " + customerId));
    }

    public Product ensureProductExists(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado com o ID: " + productId));
    }
}
