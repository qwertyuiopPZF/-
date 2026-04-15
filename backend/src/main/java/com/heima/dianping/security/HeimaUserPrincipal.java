package com.heima.dianping.security;

import java.util.List;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

public class HeimaUserPrincipal extends User {

    private final Long userId;
    private final String nickname;

    public HeimaUserPrincipal(Long userId, String mobile, String nickname, String encodedPassword) {
        super(mobile, encodedPassword, List.of(new SimpleGrantedAuthority("ROLE_USER")));
        this.userId = userId;
        this.nickname = nickname;
    }

    public Long getUserId() {
        return userId;
    }

    public String getNickname() {
        return nickname;
    }
}
