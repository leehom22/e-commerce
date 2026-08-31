package com.ecommerce.shopee.auth.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
    
    private final SecretKey secretKey;
    private final long expiration;

    public JwtService(
        @Value("${jwt.secret}") String secret,
        @Value("${jwt.expiration}") long expiration
    ) {
        this.secretKey = Keys.hmacShaKeyFor(
            secret.getBytes(StandardCharsets.UTF_8)
        );

        this.expiration = expiration;
    }

    public String generateToken(
        Long userId,
        String email
    ) {
        Date now = new Date();

        Date expirationDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                    .subject(email)
                    .claim("userId", userId)
                    .issuedAt(now)
                    .expiration(expirationDate)
                    .signWith(secretKey)
                    .compact();
    }

    public String extractEmail(String token) {
        return extractAllClaims(token)
                .getSubject();
    }

    public Long extractUserId(String token) {
        return extractAllClaims(token)
                .get("userId",Long.class);
    }

    public boolean isTokenValid(String token){
        try {
            Claims claims = extractAllClaims(token);

            return claims.getExpiration()
                    .after(new Date());
        } catch (Exception e) {
            // TODO: handle exception
            return false;
        }
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()    
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
