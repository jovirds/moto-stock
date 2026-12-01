package dev.gui.moto_stock.modules.catalog.service;

import dev.gui.moto_stock.modules.catalog.dto.response.ProductFavoriteResponse;
import dev.gui.moto_stock.modules.catalog.ensurer.ProductFavoriteEnsurer;
import dev.gui.moto_stock.modules.catalog.entity.Product;
import dev.gui.moto_stock.modules.catalog.entity.ProductFavorite;
import dev.gui.moto_stock.modules.catalog.mapper.ProductFavoriteMapper;
import dev.gui.moto_stock.modules.catalog.repository.ProductFavoriteRepository;
import dev.gui.moto_stock.modules.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductFavoriteService {

    private final ProductFavoriteRepository productFavoriteRepository;

    private final ProductFavoriteEnsurer productFavoriteEnsurer;

    private final ProductFavoriteMapper productFavoriteMapper;

    @Transactional
    public ProductFavoriteResponse addFavorite(Long productId, Long authenticatedUserId) {
        Product product = productFavoriteEnsurer.ensureProductExists(productId);
        productFavoriteEnsurer.ensureProductIsActive(product);
        User user = productFavoriteEnsurer.ensureUserExists(authenticatedUserId);
        productFavoriteEnsurer.ensureNotAlreadyFavorited(authenticatedUserId, productId);

        ProductFavorite favorite = ProductFavorite.builder()
                .user(user)
                .product(product)
                .build();

        return productFavoriteMapper.toResponse(productFavoriteRepository.save(favorite));
    }

    @Transactional
    public void removeFavorite(Long productId, Long authenticatedUserId) {
        productFavoriteEnsurer.ensureProductExists(productId);
        productFavoriteRepository.deleteByUserIdAndProductId(authenticatedUserId, productId);
    }

    @Transactional(readOnly = true)
    public List<ProductFavoriteResponse> listFavorites(Long authenticatedUserId) {
        return productFavoriteRepository.findAllActiveByUserId(authenticatedUserId).stream()
                .map(productFavoriteMapper::toResponse)
                .toList();
    }
}
