package com.heima.dianping.service;

import com.heima.dianping.api.dto.LoginRequest;
import com.heima.dianping.api.dto.RegisterRequest;
import com.heima.dianping.api.vo.UserVO;
import com.heima.dianping.domain.User;
import com.heima.dianping.repo.UserRepository;
import com.heima.dianping.security.JwtService;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public Map<String, Object> register(RegisterRequest req) {
        if (userRepository.existsByMobile(req.getMobile())) {
            throw new IllegalArgumentException("手机号已注册");
        }
        User u = new User();
        u.setMobile(req.getMobile());
        u.setPassword(passwordEncoder.encode(req.getPassword()));
        u.setNickname(req.getNickname());
        u.setAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed="
                + URLEncoder.encode(req.getNickname(), StandardCharsets.UTF_8));
        userRepository.save(u);
        return tokenPayload(u);
    }

    public Map<String, Object> login(LoginRequest req) {
        User u = userRepository
                .findByMobile(req.getMobile())
                .orElseThrow(() -> new IllegalArgumentException("手机号或密码错误"));
        if (!passwordEncoder.matches(req.getPassword(), u.getPassword())) {
            throw new IllegalArgumentException("手机号或密码错误");
        }
        return tokenPayload(u);
    }

    private Map<String, Object> tokenPayload(User u) {
        String token = jwtService.createToken(u.getId(), u.getMobile(), u.getNickname());
        Map<String, Object> m = new HashMap<>();
        m.put("token", token);
        m.put("user", UserVO.from(u));
        return m;
    }
}
