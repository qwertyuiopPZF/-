package com.heima.dianping.bootstrap;

import com.heima.dianping.domain.Category;
import com.heima.dianping.domain.Favorite;
import com.heima.dianping.domain.Review;
import com.heima.dianping.domain.Shop;
import com.heima.dianping.domain.User;
import com.heima.dianping.repo.CategoryRepository;
import com.heima.dianping.repo.FavoriteRepository;
import com.heima.dianping.repo.ReviewRepository;
import com.heima.dianping.repo.ShopRepository;
import com.heima.dianping.repo.UserRepository;
import com.heima.dianping.service.ReviewService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(1)
public class DemoDataLoader implements ApplicationRunner {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final ShopRepository shopRepository;
    private final ReviewRepository reviewRepository;
    private final FavoriteRepository favoriteRepository;
    private final PasswordEncoder passwordEncoder;
    private final ReviewService reviewService;

    public DemoDataLoader(
            CategoryRepository categoryRepository,
            UserRepository userRepository,
            ShopRepository shopRepository,
            ReviewRepository reviewRepository,
            FavoriteRepository favoriteRepository,
            PasswordEncoder passwordEncoder,
            ReviewService reviewService) {
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.shopRepository = shopRepository;
        this.reviewRepository = reviewRepository;
        this.favoriteRepository = favoriteRepository;
        this.passwordEncoder = passwordEncoder;
        this.reviewService = reviewService;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (categoryRepository.count() > 0) {
            return;
        }
        addCat("美食", 1, "🍜");
        addCat("丽人", 2, "💇");
        addCat("运动健身", 3, "🏃");
        addCat("KTV", 4, "🎤");
        addCat("酒店", 5, "🏨");
        addCat("休闲娱乐", 6, "🎮");

        User u = new User();
        u.setMobile("13900139000");
        u.setPassword(passwordEncoder.encode("123456"));
        u.setNickname("黑马用户");
        u.setAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=demo");
        userRepository.save(u);

        List<Long> shopIds = new ArrayList<>();
        shopIds.add(
                saveShop(1L, "老王私房菜", "朝阳区", "望京 SOHO T1 底商", "010-88880001", "https://picsum.photos/seed/s1/800/600,https://picsum.photos/seed/s1b/800/600"));
        shopIds.add(
                saveShop(1L, "川味小馆", "海淀区", "中关村大街 88 号", "010-88880002", "https://picsum.photos/seed/s2/800/600"));
        shopIds.add(saveShop(2L, "悦己造型", "朝阳区", "三里屯太古里南区", "010-88880003", "https://picsum.photos/seed/s3/800/600"));
        shopIds.add(saveShop(3L, "燃动健身工作室", "西城区", "金融街购物中心 B1", "010-88880004", "https://picsum.photos/seed/s4/800/600"));
        shopIds.add(saveShop(4L, "星光 KTV", "丰台区", "丽泽商务区", "010-88880005", "https://picsum.photos/seed/s5/800/600"));
        shopIds.add(saveShop(5L, "如家精选酒店", "大兴区", "大兴机场附近", "010-88880006", "https://picsum.photos/seed/s6/800/600"));
        shopIds.add(saveShop(6L, "桌游轰趴馆", "通州区", "运河商务区", "010-88880007", "https://picsum.photos/seed/s7/800/600"));

        Long uid = u.getId();
        rev(uid, shopIds.get(0), 5, "口味正宗，服务热情，适合聚餐！");
        rev(uid, shopIds.get(0), 4, "排队略久，总体满意。");
        rev(uid, shopIds.get(1), 5, "麻辣鲜香，性价比高。");
        rev(uid, shopIds.get(2), 5, "发型师专业，环境不错。");
        rev(uid, shopIds.get(3), 4, "器械齐全，教练负责。");
        rev(uid, shopIds.get(4), 3, "音响一般，价格适中。");
        rev(uid, shopIds.get(5), 5, "干净卫生，接送机方便。");
        rev(uid, shopIds.get(6), 5, "朋友聚会首选，游戏种类多。");

        for (Long sid : shopIds) {
            reviewService.refreshShopStats(sid);
        }

        Favorite fav = new Favorite();
        fav.setUserId(uid);
        fav.setShopId(shopIds.get(0));
        favoriteRepository.save(fav);
    }

    private void addCat(String name, int order, String icon) {
        Category c = new Category();
        c.setName(name);
        c.setSortOrder(order);
        c.setIcon(icon);
        categoryRepository.save(c);
    }

    private Long saveShop(Long categoryId, String name, String area, String address, String phone, String images) {
        Shop s = new Shop();
        s.setCategoryId(categoryId);
        s.setName(name);
        s.setArea(area);
        s.setAddress(address);
        s.setPhone(phone);
        s.setImages(images);
        shopRepository.save(s);
        return s.getId();
    }

    private void rev(Long userId, Long shopId, int stars, String content) {
        Review r = new Review();
        r.setUserId(userId);
        r.setShopId(shopId);
        r.setStars(stars);
        r.setContent(content);
        reviewRepository.save(r);
    }
}
