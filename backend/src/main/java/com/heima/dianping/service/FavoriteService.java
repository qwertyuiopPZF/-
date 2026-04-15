package com.heima.dianping.service;

import com.heima.dianping.domain.Favorite;
import com.heima.dianping.repo.FavoriteRepository;
import com.heima.dianping.repo.ShopRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final ShopRepository shopRepository;

    public FavoriteService(FavoriteRepository favoriteRepository, ShopRepository shopRepository) {
        this.favoriteRepository = favoriteRepository;
        this.shopRepository = shopRepository;
    }

    @Transactional
    public void add(Long userId, Long shopId) {
        if (!shopRepository.existsById(shopId)) {
            throw new IllegalArgumentException("商户不存在");
        }
        if (favoriteRepository.existsByUserIdAndShopId(userId, shopId)) {
            return;
        }
        Favorite f = new Favorite();
        f.setUserId(userId);
        f.setShopId(shopId);
        favoriteRepository.save(f);
    }

    @Transactional
    public void remove(Long userId, Long shopId) {
        favoriteRepository.findByUserIdAndShopId(userId, shopId).ifPresent(favoriteRepository::delete);
    }
}
