package com.shopverse.auth.security;

import com.shopverse.auth.entity.User;
import com.shopverse.auth.repository.UserRepository;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    private final UserRepository userRepository;

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    public JwtService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(secret));
    }

    public String generateToken(User user) {

        return Jwts.builder()
                .subject(user.getEmail())
                .claim("userId", user.getId())
                .claim("role", user.getRole().name())
                .claim("tokenVersion", user.getTokenVersion())
                .issuer("shopverse-auth")
                .issuedAt(new Date())
                .expiration(
                        new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey())
                .compact();
    }

    public Claims extractClaims(String token) {

        return Jwts.parser()
                .verifyWith(getSigningKey())
                .requireIssuer("shopverse-auth")
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractEmail(String token) {
        return extractClaims(token).getSubject();
    }

    public boolean isTokenValid(String token, String email) {

        Claims claims = extractClaims(token);

        if (!email.equals(claims.getSubject())
                || !claims.getExpiration().after(new Date())) {
            return false;
        }

        Object version = claims.get("tokenVersion");
        Object userId = claims.get("userId");

        if (!(version instanceof Number tokenVersion)
                || !(userId instanceof Number tokenUserId)) {
            return false;
        }

        User user = userRepository.findByEmail(email)
                .orElse(null);

        return user != null
                && user.getId().longValue() == tokenUserId.longValue()
                && user.getTokenVersion() == tokenVersion.longValue();
    }
}