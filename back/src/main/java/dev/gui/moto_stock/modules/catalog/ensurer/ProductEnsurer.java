package dev.gui.moto_stock.modules.catalog.ensurer;

import dev.gui.moto_stock.modules.catalog.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductEnsurer {

    private final ProductRepository productRepository;


    public void ensureSkuNotExists(String sku) {
        if (productRepository.findBySKU(sku).isPresent()) {
            throw new IllegalArgumentException("Já existe um produto cadastrado com o SKU: " + sku);
        }
    }

    public void ensureBarcodeNotExists(String barcode) {
        if (productRepository.findByBarcode(barcode).isPresent()) {
            throw new IllegalArgumentException("Já existe um produto cadastrado com o código de barras: " + barcode);
        }
    }


    public void ensureSkuAvailableForUpdate(String newSku, String existingSku) {
        if (!existingSku.equals(newSku) && productRepository.findBySKU(newSku).isPresent()) {
            throw new IllegalArgumentException("Já existe outro produto cadastrado com o SKU: " + newSku);
        }
    }

    public void ensureBarcodeAvailableForUpdate(String newBarcode, String existingBarcode) {
        if (!existingBarcode.equals(newBarcode) && productRepository.findByBarcode(newBarcode).isPresent()) {
            throw new IllegalArgumentException("Já existe outro produto cadastrado com o código de barras: " + newBarcode);
        }
    }
}