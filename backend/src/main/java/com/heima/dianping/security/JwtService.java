package com.heima.dianping.security;

import com.heima.dianping.config.HeimaJwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final HeimaJwtProperties props;

    public JwtService(HeimaJwtProperties props) {
        this.props = props;
    }

    public String createToken(Long userId, String mobile, String nickname) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(props.getExpireHours() * 3600L);
        SecretKey key = Keys.hmacShaKeyFor(padSecret(props.getSecret()).getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("mobile", mobile)
                .claim("nickname", nickname)
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(key)
                .compact();
    }

    public Claims parse(String token) {
        SecretKey key = Keys.hmacShaKeyFor(padSecret(props.getSecret()).getBytes(StandardCharsets.UTF_8));
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    private static String padSecret(String s) {
        if (s.length() >= 32) {
            return s;
        }
        return (s + "0".repeat(32)).substring(0, 32);
    }
}
