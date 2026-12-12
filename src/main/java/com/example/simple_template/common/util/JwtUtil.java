package com.example.simple_template.common.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

// @Component：注册为 Spring Bean，供 TokenAuthenticationFilter、UserController、Methods 等注入使用
@Component
public class JwtUtil {

    private SecretKey secretKey;

    // @Value：读取配置文件（application-dev.yml）中的值注入到字段，
    // ${} 为占位符写法，冒号后可以给默认值，如 @Value("${template.jwt.expire:7}")；
    // 读取失败且无默认值时，启动会直接报错
    @Value("${template.jwt.expire}")
    private long expire;

    // @PostConstruct：JVM 自带的生命周期注解，Bean 完成属性注入后自动调用一次，
    // 这里用来在启动时生成 JWT 签名密钥（注意：密钥每次重启都会变，旧 token 因此失效）
    @PostConstruct
    public void init() {
        this.secretKey = Keys.secretKeyFor(SignatureAlgorithm.HS512);
    }

    public String createToken(Long userId) {
        Date now = new Date();
        Date expireDate = new Date(now.getTime() + expire * 1000);

        return Jwts.builder()
                .setHeaderParam("typ", "JWT")
                .setSubject(userId + "")
                .setIssuedAt(now)
                .setExpiration(expireDate)
                .signWith(secretKey, SignatureAlgorithm.HS512)
                .compact();
    }

    public Claims getClaimByToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException e) {
            // 过期但仍可信：把claims 交回给上层，由过滤器判断是否续期
            return e.getClaims();
        } catch (Exception e) {
            return null;
        }
    }

    public boolean isTokenExpired(Date expiration) {
        return expiration.before(new Date());
    }

    public Long getUserId(String token) {
        Claims claims = getClaimByToken(token);
        if (claims != null) {
            return Long.parseLong(claims.getSubject());
        }
        return null;
    }
}
