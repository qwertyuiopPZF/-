package com.heima.dianping.repo;

import com.heima.dianping.domain.Review;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByShopIdOrderByCreatedAtDesc(Long shopId);

    long countByShopId(Long shopId);

    @Query("SELECT COALESCE(AVG(r.stars), 0) FROM Review r WHERE r.shopId = :shopId")
    Double averageStars(@Param("shopId") Long shopId);

    List<Review> findByUserIdOrderByCreatedAtDesc(Long userId);
}
