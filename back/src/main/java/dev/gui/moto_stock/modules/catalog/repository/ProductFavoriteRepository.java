package dev.gui.moto_stock.modules.catalog.repository;

import dev.gui.moto_stock.modules.catalog.entity.ProductFavorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductFavoriteRepository extends JpaRepository<ProductFavorite, Long> {

    boolean existsByUserIdAndProductId(Long userId, Long productId);

    void deleteByUserIdAndProductId(Long userId, Long productId);

    @Query("""
            SELECT pf FROM ProductFavorite pf
            JOIN FETCH pf.product p
            WHERE pf.user.id = :userId
              AND p.isActive = true
            ORDER BY pf.createdAt DESC
            """)
    List<ProductFavorite> findAllActiveByUserId(@Param("userId") Long userId);
}
