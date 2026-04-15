package com.heima.dianping.service;

import com.heima.dianping.api.vo.PageResponse;
import com.heima.dianping.api.vo.ShopDetailVO;
import com.heima.dianping.api.vo.ShopSummaryVO;
import com.heima.dianping.domain.Category;
import com.heima.dianping.domain.Shop;
import com.heima.dianping.repo.CategoryRepository;
import com.heima.dianping.repo.FavoriteRepository;
import com.heima.dianping.repo.ShopRepository;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class ShopService {

    private final ShopRepository shopRepository;
    private final CategoryRepository categoryRepository;
    private final FavoriteRepository favoriteRepository;

    public ShopService(
            ShopRepository shopRepository, CategoryRepository categoryRepository, FavoriteRepository favoriteRepository) {
        this.shopRepository = shopRepository;
        this.categoryRepository = categoryRepository;
        this.favoriteRepository = favoriteRepository;
    }

    public PageResponse<ShopSummaryVO> page(Long categoryId, String keyword, int page, int size) {
        String kw = keyword == null ? "" : keyword.trim();
        PageRequest pr = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "avgScore").and(Sort.by("reviewCount")));
        Page<Shop> pg = shopRepository.search(categoryId, kw, pr);
        Map<Long, String> catMap =
                categoryRepository.findAll().stream().collect(Collectors.toMap(Category::getId, Category::getName));
        List<ShopSummaryVO> list = pg.getContent().stream().map(s -> toSummary(s, catMap)).toList();
        return new PageResponse<>(list, pg.getTotalElements(), pg.getNumber(), pg.getSize(), pg.getTotalPages());
    }

    public ShopDetailVO detail(Long id, Long currentUserId) {
        Shop s = shopRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("商户不存在"));
        Map<Long, String> catMap =
                categoryRepository.findAll().stream().collect(Collectors.toMap(Category::getId, Category::getName));
        ShopDetailVO vo = new ShopDetailVO();
        vo.setId(s.getId());
        vo.setName(s.getName());
        vo.setCategoryId(s.getCategoryId());
        vo.setCategoryName(catMap.getOrDefault(s.getCategoryId(), ""));
        vo.setArea(s.getArea());
        vo.setAddress(s.getAddress());
        vo.setPhone(s.getPhone());
        vo.setImages(parseImages(s.getImages()));
        vo.setAvgScore(s.getAvgScore());
        vo.setReviewCount(s.getReviewCount());
        boolean fav = currentUserId != null && favoriteRepository.existsByUserIdAndShopId(currentUserId, id);
        vo.setFavorited(fav);
        return vo;
    }

    private ShopSummaryVO toSummary(Shop s, Map<Long, String> catMap) {
        ShopSummaryVO vo = new ShopSummaryVO();
        vo.setId(s.getId());
        vo.setName(s.getName());
        vo.setCategoryName(catMap.getOrDefault(s.getCategoryId(), ""));
        vo.setArea(s.getArea());
        vo.setAddress(s.getAddress());
        List<String> imgs = parseImages(s.getImages());
        vo.setCover(imgs.isEmpty() ? "https://picsum.photos/seed/shop" + s.getId() + "/800/450" : imgs.get(0));
        vo.setAvgScore(s.getAvgScore());
        vo.setReviewCount(s.getReviewCount());
        return vo;
    }

    private static List<String> parseImages(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        return Arrays.stream(raw.split(",")).map(String::trim).filter(t -> !t.isEmpty()).toList();
    }
}
