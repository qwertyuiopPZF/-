package com.heima.dianping.api.vo;

import com.heima.dianping.domain.User;

public class UserVO {

    private Long id;
    private String mobile;
    private String nickname;
    private String avatar;

    public static UserVO from(User u) {
        UserVO vo = new UserVO();
        vo.id = u.getId();
        vo.mobile = mask(u.getMobile());
        vo.nickname = u.getNickname();
        vo.avatar = u.getAvatar();
        return vo;
    }

    private static String mask(String m) {
        if (m == null || m.length() < 11) {
            return m;
        }
        return m.substring(0, 3) + "****" + m.substring(7);
    }

    public Long getId() {
        return id;
    }

    public String getMobile() {
        return mobile;
    }

    public String getNickname() {
        return nickname;
    }

    public String getAvatar() {
        return avatar;
    }
}
