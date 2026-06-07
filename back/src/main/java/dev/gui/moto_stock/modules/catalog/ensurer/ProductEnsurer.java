package dev.gui.moto_stock.modules.catalog.ensurer;

import dev.gui.moto_stock.core.exception.BusinessRuleException;
import dev.gui.moto_stock.core.exception.ResourceNotFoundException;
import dev.gui.moto_stock.modules.catalog.entity.Category;
import dev.gui.moto_stock.modules.catalog.entity.Product;
import dev.gui.moto_stock.modules.catalog.repository.CategoryRepository;
import dev.gui.moto_stock.modules.catalog.repository.ProductRepository;
import dev.gui.moto_stock.modules.partner.entity.Supplier;
import dev.gui.moto_stock.modules.partner.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@RequiredArgsConstructor
public class ProductEnsurer {

    private final ProductRepository productRepository;

    private final CategoryRepository categoryRepository;

    private final SupplierRepository supplierRepository;


    public void ensureSkuNotExists(String sku) {
        if (productRepository.findBySku(sku).isPresent()) {
            throw new BusinessRuleException("Já existe um produto cadastrado com o SKU: " + sku);
        }
    }

    public void ensureBarcodeNotExists(String barcode) {
        if (productRepository.findByBarcode(barcode).isPresent()) {
            throw new BusinessRuleException("Já existe um produto cadastrado com o código de barras: " + barcode);
        }
    }

    public void ensureSkuAvailableForUpdate(String newSku, String existingSku) {
        if (!existingSku.equals(newSku) && productRepository.findBySku(newSku).isPresent()) {
            throw new BusinessRuleException("Já existe outro produto cadastrado com o SKU: " + newSku);
        }
    }

    public void ensureBarcodeAvailableForUpdate(String newBarcode, String existingBarcode) {
        if (!existingBarcode.equals(newBarcode) && productRepository.findByBarcode(newBarcode).isPresent()) {
            throw new BusinessRuleException("Já existe outro produto cadastrado com o código de barras: " + newBarcode);
        }
    }

    public void ensureProductIsActive(Product product) {
        if (!product.getIsActive()) {
            throw new BusinessRuleException("Este produto já está inativo no sistema.");
        }
    }

    public void ensureStockQuantityWasNotChanged(Integer currentStockQuantity, Integer requestedStockQuantity) {
        if (!Objects.equals(currentStockQuantity, requestedStockQuantity)) {
            throw new BusinessRuleException("Estoque não pode ser alterado pelo cadastro do produto. Use movimentações de estoque.");
        }
    }

    public Product ensureProductExists(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado com o ID: " + id));
    }

    public Product ensureProductExistsBySku(String sku) {
        return productRepository.findBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado com o SKU: " + sku));
    }

    public Product ensureProductExistsByBarcode(String barcode) {
        return productRepository.findByBarcode(barcode)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado com o código de barras: " + barcode));
    }

    public Category ensureCategoryExists(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada com o ID: " + categoryId));
    }

    public Supplier ensureSupplierExists(Long supplierId) {
        return supplierRepository.findById(supplierId)
                .orElseThrow(() -> new ResourceNotFoundException("Fornecedor não encontrado com o ID: " + supplierId));
    }

    public Product ensureActiveProductExists(Long id) {
    return productRepository.findByIdAndIsActiveTrue(id)
            .orElseThrow(() -> new ResourceNotFoundException("Produto ativo não encontrado."));
    }

    public Product ensureActiveProductExistsBySku(String sku) {
        return productRepository.findBySkuAndIsActiveTrue(sku)
                .orElseThrow(() -> new ResourceNotFoundException("Produto ativo não encontrado com SKU: " + sku));
    }

    public Product ensureActiveProductExistsByBarcode(String barcode) {
        return productRepository.findByBarcodeAndIsActiveTrue(barcode)
                .orElseThrow(() -> new ResourceNotFoundException("Produto ativo não encontrado com código de barras: " + barcode));
    }
}
