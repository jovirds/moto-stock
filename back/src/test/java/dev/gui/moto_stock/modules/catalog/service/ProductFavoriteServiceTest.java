package dev.gui.moto_stock.modules.catalog.service;

import dev.gui.moto_stock.core.exception.BusinessRuleException;
import dev.gui.moto_stock.core.exception.ResourceNotFoundException;
import dev.gui.moto_stock.modules.catalog.dto.response.ProductFavoriteResponse;
import dev.gui.moto_stock.modules.catalog.ensurer.ProductFavoriteEnsurer;
import dev.gui.moto_stock.modules.catalog.entity.Product;
import dev.gui.moto_stock.modules.catalog.entity.ProductFavorite;
import dev.gui.moto_stock.modules.catalog.mapper.ProductFavoriteMapper;
import dev.gui.moto_stock.modules.catalog.repository.ProductFavoriteRepository;
import dev.gui.moto_stock.modules.user.entity.User;
import dev.gui.moto_stock.modules.user.entity.enums.AppRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductFavoriteServiceTest {

    @Mock
    private ProductFavoriteRepository productFavoriteRepository;

    @Mock
    private ProductFavoriteEnsurer productFavoriteEnsurer;

    @Mock
    private ProductFavoriteMapper productFavoriteMapper;

    @InjectMocks
    private ProductFavoriteService productFavoriteService;

    private User user;
    private Product activeProduct;
    private ProductFavorite favorite;
    private ProductFavoriteResponse favoriteResponse;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .name("João")
                .email("joao@motostock.dev")
                .password("encoded")
                .role(AppRole.EMPLOYEE)
                .build();
        user.setId(1L);

        activeProduct = Product.builder()
                .name("Capacete X1")
                .brand("LS2")
                .sku("CAP-001")
                .salePrice(new BigDecimal("499.90"))
                .stockQuantity(10)
                .isActive(true)
                .build();
        activeProduct.setId(10L);

        favorite = ProductFavorite.builder()
                .user(user)
                .product(activeProduct)
                .build();
        favorite.setId(100L);

        favoriteResponse = new ProductFavoriteResponse(
                100L, 10L, "Capacete X1", "LS2", "CAP-001",
                new BigDecimal("499.90"), 10, LocalDateTime.now()
        );
    }

    @Test
    void addFavorite_ShouldSaveAndReturnResponse() {
        when(productFavoriteEnsurer.ensureProductExists(10L)).thenReturn(activeProduct);
        when(productFavoriteEnsurer.ensureUserExists(1L)).thenReturn(user);
        when(productFavoriteRepository.save(any(ProductFavorite.class))).thenReturn(favorite);
        when(productFavoriteMapper.toResponse(favorite)).thenReturn(favoriteResponse);

        ProductFavoriteResponse result = productFavoriteService.addFavorite(10L, 1L);

        assertEquals(10L, result.productId());
        verify(productFavoriteEnsurer).ensureProductIsActive(activeProduct);
        verify(productFavoriteEnsurer).ensureNotAlreadyFavorited(1L, 10L);
        verify(productFavoriteRepository).save(any(ProductFavorite.class));
    }

    @Test
    void addFavorite_ShouldThrowWhenProductNotFound() {
        when(productFavoriteEnsurer.ensureProductExists(99L))
                .thenThrow(new ResourceNotFoundException("Produto não encontrado com o ID: 99"));

        assertThrows(ResourceNotFoundException.class, () -> productFavoriteService.addFavorite(99L, 1L));
        verify(productFavoriteRepository, never()).save(any());
    }

    @Test
    void addFavorite_ShouldThrowWhenProductIsInactive() {
        activeProduct.setIsActive(false);
        when(productFavoriteEnsurer.ensureProductExists(10L)).thenReturn(activeProduct);
        doThrow(new BusinessRuleException("Produto inativo não pode ser favoritado."))
                .when(productFavoriteEnsurer).ensureProductIsActive(activeProduct);

        assertThrows(BusinessRuleException.class, () -> productFavoriteService.addFavorite(10L, 1L));
        verify(productFavoriteRepository, never()).save(any());
    }

    @Test
    void addFavorite_ShouldThrowWhenAlreadyFavorited() {
        when(productFavoriteEnsurer.ensureProductExists(10L)).thenReturn(activeProduct);
        when(productFavoriteEnsurer.ensureUserExists(1L)).thenReturn(user);
        doThrow(new DataIntegrityViolationException("Produto já favoritado pelo usuário."))
                .when(productFavoriteEnsurer).ensureNotAlreadyFavorited(1L, 10L);

        assertThrows(DataIntegrityViolationException.class, () -> productFavoriteService.addFavorite(10L, 1L));
        verify(productFavoriteRepository, never()).save(any());
    }

    @Test
    void removeFavorite_ShouldBeIdempotent() {
        when(productFavoriteEnsurer.ensureProductExists(10L)).thenReturn(activeProduct);

        productFavoriteService.removeFavorite(10L, 1L);

        verify(productFavoriteRepository).deleteByUserIdAndProductId(1L, 10L);
    }

    @Test
    void removeFavorite_ShouldThrowWhenProductNotFound() {
        when(productFavoriteEnsurer.ensureProductExists(99L))
                .thenThrow(new ResourceNotFoundException("Produto não encontrado com o ID: 99"));

        assertThrows(ResourceNotFoundException.class, () -> productFavoriteService.removeFavorite(99L, 1L));
        verify(productFavoriteRepository, never()).deleteByUserIdAndProductId(any(), any());
    }

    @Test
    void listFavorites_ShouldReturnOnlyUserActiveFavorites() {
        when(productFavoriteRepository.findAllActiveByUserId(1L)).thenReturn(List.of(favorite));
        when(productFavoriteMapper.toResponse(favorite)).thenReturn(favoriteResponse);

        List<ProductFavoriteResponse> result = productFavoriteService.listFavorites(1L);

        assertEquals(1, result.size());
        assertEquals("Capacete X1", result.getFirst().productName());
    }
}
