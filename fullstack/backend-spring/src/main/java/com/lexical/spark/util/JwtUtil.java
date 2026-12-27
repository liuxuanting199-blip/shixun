package com.lexical.spark.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类
 */
@Component
public class JwtUtil {

    private final SecretKey secretKey;
    private final long expiresIn;

    public JwtUtil(@Value("${lexical.jwt.secret}") String secret,
                   @Value("${lexical.jwt.expires-in}") long expiresIn) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiresIn = expiresIn * 1000L;
    }

    public String generateToken(Long id, String type, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", id);
        claims.put("type", type);
        claims.put("role", role);

        Date now = new Date();
        Date expiry = new Date(now.getTime() + expiresIn);

        return Jwts.builder()
                .claims(claims)
                .subject(String.valueOf(id))
                .issuedAt(now)
                .expiration(expiry)
                .signWith(secretKey)
                .compact();
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Long getIdFromToken(String token) {
        Object id = parseToken(token).get("id");
        if (id instanceof Number n) return n.longValue();
        return Long.valueOf(id.toString());
    }

    public String getTypeFromToken(String token) {
        Object type = parseToken(token).get("type");
        return type == null ? null : type.toString();
    }
}