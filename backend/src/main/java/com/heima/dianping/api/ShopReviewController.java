package com.heima.dianping.api;

import com.heima.dianping.api.dto.CreateReviewRequest;
import com.heima.dianping.api.vo.ReviewVO;
import com.heima.dianping.security.HeimaUserPrincipal;
import com.heima.dianping.service.ReviewService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/shops/{shopId}/reviews")
public class ShopReviewController {

    private final ReviewService reviewService;

    public ShopReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping
    public List<ReviewVO> list(@PathVariable Long shopId) {
        return reviewService.listByShop(shopId);
    }

    @PostMapping
    public ReviewVO add(
            @PathVariable Long shopId,
            @Valid @RequestBody CreateReviewRequest req,
            @AuthenticationPrincipal HeimaUserPrincipal principal) {
        return reviewService.add(shopId, principal.getUserId(), req);
    }
}
