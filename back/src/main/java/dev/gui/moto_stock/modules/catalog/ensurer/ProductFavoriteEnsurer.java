package dev.gui.moto_stock.modules.catalog.ensurer;

import dev.gui.moto_stock.core.exception.BusinessRuleException;
import dev.gui.moto_stock.core.exception.ResourceNotFoundException;
import dev.gui.moto_stock.modules.catalog.entity.Product;
import dev.gui.moto_stock.modules.catalog.repository.ProductFavoriteRepository;
import dev.gui.moto_stock.modules.catalog.repository.ProductRepository;
import dev.gui.moto_stock.modules.user.entity.User;
import dev.gui.moto_stock.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductFavoriteEnsurer {

    private final ProductFavoriteRepository productFavoriteRepository;

    private final ProductRepository productRepository;

    private final UserRepository userRepository;

    public Product ensureProductExists(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado com o ID: " + productId));
    }

    public void ensureProductIsActive(Product product) {
        if (!Boolean.TRUE.equals(product.getIsActive())) {
            throw new BusinessRuleException("Produto inativo não pode ser favoritado.");
        }
    }

    public User ensureUserExists(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com o ID: " + userId));
    }

    public void ensureNotAlreadyFavorited(Long userId, Long productId) {
        if (productFavoriteRepository.existsByUserIdAndProductId(userId, productId)) {
            throw new DataIntegrityViolationException("Produto já favoritado pelo usuário.");
        }
    }
}
