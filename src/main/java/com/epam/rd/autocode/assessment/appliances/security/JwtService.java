package com.epam.rd.autocode.assessment.appliances.security;

import com.epam.rd.autocode.assessment.appliances.config.CustomUserDetails;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;

@Service
public class JwtService {

    private static final long ACCESS_EXPIRATION = 1000L * 60 * 15;
    private static final long REFRESH_EXPIRATION = 1000L * 60 * 60 * 24 * 7;

    @Value("${jwt.secret}")
    private String secret;

    public String generateAccessToken(CustomUserDetails user) {
        return buildToken(user, ACCESS_EXPIRATION);
    }

    public String generateRefreshToken(CustomUserDetails user) {
        return buildToken(user, REFRESH_EXPIRATION);
    }

    private String buildToken(CustomUserDetails user, long expirationTime) {
        return Jwts.builder()
                .subject(user.getUsername())
                .claim("roles", extractRolesFromUser(user))
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(getSigningKey())
                .compact();
    }

    private List<String> extractRolesFromUser(CustomUserDetails user) {
        return user.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    @SuppressWarnings("unchecked")
    public List<String> extractRoles(String token) {
        return extractAllClaims(token).get("roles", List.class);
    }

    public boolean isTokenValid(String token) {
        try {
            extractAllClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }
}
