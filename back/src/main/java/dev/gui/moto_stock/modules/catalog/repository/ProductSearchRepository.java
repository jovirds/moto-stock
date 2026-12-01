package dev.gui.moto_stock.modules.catalog.repository;

import dev.gui.moto_stock.modules.catalog.entity.Product;

import java.util.List;

public interface ProductSearchRepository {

    List<Product> searchActiveProducts(String escapedTerm, int offset, int limit);

    long countActiveProducts(String escapedTerm);
}
