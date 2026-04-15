package com.heima.dianping.api;

import com.heima.dianping.api.vo.PageResponse;
import com.heima.dianping.api.vo.ShopDetailVO;
import com.heima.dianping.api.vo.ShopSummaryVO;
import com.heima.dianping.security.HeimaUserPrincipal;
import com.heima.dianping.service.FavoriteService;
import com.heima.dianping.service.ShopService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/shops")
public class ShopController {

    private final ShopService shopService;
    private final FavoriteService favoriteService;

    public ShopController(ShopService shopService, FavoriteService favoriteService) {
        this.shopService = shopService;
        this.favoriteService = favoriteService;
    }

    @GetMapping
    public PageResponse<ShopSummaryVO> page(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return shopService.page(categoryId, keyword, page, size);
    }

    @GetMapping("/{id}")
    public ShopDetailVO detail(@PathVariable Long id, @AuthenticationPrincipal Object principal) {
        Long uid = principal instanceof HeimaUserPrincipal hp ? hp.getUserId() : null;
        return shopService.detail(id, uid);
    }

    @PostMapping("/{id}/favorite")
    public void addFavorite(@PathVariable Long id, @AuthenticationPrincipal HeimaUserPrincipal principal) {
        favoriteService.add(principal.getUserId(), id);
    }

    @DeleteMapping("/{id}/favorite")
    public void removeFavorite(@PathVariable Long id, @AuthenticationPrincipal HeimaUserPrincipal principal) {
        favoriteService.remove(principal.getUserId(), id);
    }
}
