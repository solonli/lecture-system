package com.lecture.common.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

/**
 * JWT工具类
 */
@Slf4j
public class JwtUtils {

    private JwtUtils() {
    }

    /**
     * 生成JWT Token
     *
     * @param secret     密钥
     * @param expiration 过期时间(毫秒)
     * @param claims     载荷数据
     * @return Token字符串
     */
    public static String generateToken(String secret, long expiration, Map<String, Object> claims) {
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        Date now = new Date();
        Date expireDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .claims(claims)
                .issuedAt(now)
                .expiration(expireDate)
                .signWith(key)
                .compact();
    }

    /**
     * 解析JWT Token
     *
     * @param secret 密钥
     * @param token  Token字符串
     * @return Claims
     */
    public static Claims parseToken(String secret, String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
            return Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            log.warn("Token已过期: {}", e.getMessage());
            throw new RuntimeException("Token已过期");
        } catch (Exception e) {
            log.warn("Token解析失败: {}", e.getMessage());
            throw new RuntimeException("Token无效");
        }
    }

    /**
     * 验证Token是否有效
     *
     * @param secret 密钥
     * @param token  Token字符串
     * @return 是否有效
     */
    public static boolean validateToken(String secret, String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
            Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
            return true;
        } catch (Exception e) {
            log.warn("Token验证失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 从Token中获取用户ID
     *
     * @param secret 密钥
     * @param token  Token字符串
     * @return 用户ID
     */
    public static Long getUserId(String secret, String token) {
        Claims claims = parseToken(secret, token);
        return claims.get("userId", Long.class);
    }

    /**
     * 从Token中获取用户名
     *
     * @param secret 密钥
     * @param token  Token字符串
     * @return 用户名
     */
    public static String getUsername(String secret, String token) {
        Claims claims = parseToken(secret, token);
        return claims.get("username", String.class);
    }

    /**
     * 判断Token是否过期
     *
     * @param secret 密钥
     * @param token  Token字符串
     * @return 是否过期
     */
    public static boolean isTokenExpired(String secret, String token) {
        try {
            Claims claims = parseToken(secret, token);
            return claims.getExpiration().before(new Date());
        } catch (ExpiredJwtException e) {
            return true;
        }
    }
}
