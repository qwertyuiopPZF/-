package com.heima.dianping.repo;

import com.heima.dianping.domain.Shop;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ShopRepository extends JpaRepository<Shop, Long> {

    @Query(
            "SELECT s FROM Shop s WHERE (:categoryId IS NULL OR :categoryId = 0 OR s.categoryId = :categoryId) AND (:keyword IS NULL OR :keyword = '' OR LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Shop> search(@Param("categoryId") Long categoryId, @Param("keyword") String keyword, Pageable pageable);
}
