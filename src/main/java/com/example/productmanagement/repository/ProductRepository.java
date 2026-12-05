package com.example.productmanagement.repository;

import com.example.productmanagement.entity.Product;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Integer> {

    List<Product> findAllByOrderByProductIdAsc();

    List<Product> findByPriceGreaterThanEqualOrderByProductIdAsc(BigDecimal minPrice);

    List<Product> findByCategoryIgnoreCaseOrderByProductIdAsc(String category);

    List<Product> findByOrderByQuantityDesc(Pageable pageable);

    @Query("SELECT p FROM Product p ORDER BY p.quantity DESC")
    List<Product> findTopNByOrderByQuantityDesc(Pageable pageable);

    @Query("SELECT COALESCE(MAX(p.productId), 0) FROM Product p")
    Integer findMaxProductId();

    @Modifying
    @Query("UPDATE Product p SET p.productId = :newId WHERE p.productId = :oldId")
    void updateProductId(@Param("oldId") Integer oldId, @Param("newId") Integer newId);
}
