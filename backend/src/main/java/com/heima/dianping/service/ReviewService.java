package com.heima.dianping.service;

import com.heima.dianping.api.dto.CreateReviewRequest;
import com.heima.dianping.api.vo.ReviewVO;
import com.heima.dianping.domain.Review;
import com.heima.dianping.domain.Shop;
import com.heima.dianping.domain.User;
import com.heima.dianping.repo.ReviewRepository;
import com.heima.dianping.repo.ShopRepository;
import com.heima.dianping.repo.UserRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ShopRepository shopRepository;
    private final UserRepository userRepository;

    public ReviewService(
            ReviewRepository reviewRepository, ShopRepository shopRepository, UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.shopRepository = shopRepository;
        this.userRepository = userRepository;
    }

    public List<ReviewVO> listByShop(Long shopId) {
        if (!shopRepository.existsById(shopId)) {
            throw new IllegalArgumentException("商户不存在");
        }
        List<Review> list = reviewRepository.findByShopIdOrderByCreatedAtDesc(shopId);
        Map<Long, User> users =
                userRepository.findAllById(list.stream().map(Review::getUserId).distinct().toList()).stream()
                        .collect(Collectors.toMap(User::getId, u -> u));
        return list.stream().map(r -> toVo(r, users.get(r.getUserId()), null)).toList();
    }

    public List<ReviewVO> myReviews(Long userId) {
        List<Review> list = reviewRepository.findByUserIdOrderByCreatedAtDesc(userId);
        Map<Long, Shop> shops =
                shopRepository.findAllById(list.stream().map(Review::getShopId).distinct().toList()).stream()
                        .collect(Collectors.toMap(Shop::getId, s -> s));
        Map<Long, User> users =
                userRepository.findAllById(list.stream().map(Review::getUserId).distinct().toList()).stream()
                        .collect(Collectors.toMap(User::getId, u -> u));
        return list.stream()
                .map(r -> toVo(r, users.get(r.getUserId()), shops.get(r.getShopId())))
                .toList();
    }

    @Transactional
    public ReviewVO add(Long shopId, Long userId, CreateReviewRequest req) {
        Shop shop = shopRepository.findById(shopId).orElseThrow(() -> new IllegalArgumentException("商户不存在"));
        User u = userRepository.findById(userId).orElseThrow();
        Review r = new Review();
        r.setShopId(shopId);
        r.setUserId(userId);
        r.setStars(req.getStars());
        r.setContent(req.getContent());
        reviewRepository.save(r);
        refreshShopStats(shop.getId());
        return toVo(r, u, shop);
    }

    @Transactional
    public void refreshShopStats(Long shopId) {
        Shop shop = shopRepository.findById(shopId).orElseThrow();
        recalcShop(shop);
    }

    private void recalcShop(Shop shop) {
        long cnt = reviewRepository.countByShopId(shop.getId());
        Double avg = reviewRepository.averageStars(shop.getId());
        shop.setReviewCount((int) cnt);
        shop.setAvgScore(BigDecimal.valueOf(avg == null ? 0 : avg).setScale(2, RoundingMode.HALF_UP));
        shopRepository.save(shop);
    }

    private static ReviewVO toVo(Review r, User u, Shop shop) {
        ReviewVO vo = new ReviewVO();
        vo.setId(r.getId());
        vo.setShopId(r.getShopId());
        if (shop != null) {
            vo.setShopName(shop.getName());
        }
        vo.setStars(r.getStars());
        vo.setContent(r.getContent());
        vo.setCreatedAt(r.getCreatedAt());
        if (u != null) {
            vo.setNickname(u.getNickname());
            vo.setAvatar(u.getAvatar());
        }
        return vo;
    }
}
