package com.heima.dianping.api;

import com.heima.dianping.api.vo.ReviewVO;
import com.heima.dianping.api.vo.UserVO;
import com.heima.dianping.domain.User;
import com.heima.dianping.repo.UserRepository;
import com.heima.dianping.security.HeimaUserPrincipal;
import com.heima.dianping.service.ReviewService;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserRepository userRepository;
    private final ReviewService reviewService;

    public UserController(UserRepository userRepository, ReviewService reviewService) {
        this.userRepository = userRepository;
        this.reviewService = reviewService;
    }

    @GetMapping("/me")
    public UserVO me(@AuthenticationPrincipal HeimaUserPrincipal principal) {
        User u = userRepository.findById(principal.getUserId()).orElseThrow();
        return UserVO.from(u);
    }

    @GetMapping("/reviews")
    public List<ReviewVO> myReviews(@AuthenticationPrincipal HeimaUserPrincipal principal) {
        return reviewService.myReviews(principal.getUserId());
    }
}
