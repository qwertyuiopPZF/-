package com.heima.dianping.repo;

import com.heima.dianping.domain.Favorite;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    boolean existsByUserIdAndShopId(Long userId, Long shopId);

    Optional<Favorite> findByUserIdAndShopId(Long userId, Long shopId);

    long countByUserId(Long userId);
}
