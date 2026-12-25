package com.literandltx.jwtoauthdemo.security.util;

import com.literandltx.jwtoauthdemo.config.env.JwtConfig;
import com.literandltx.jwtoauthdemo.model.Role;
import com.literandltx.jwtoauthdemo.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.xml.crypto.Data;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.function.Function;

@Component
public class AccessTokenGenerator {

    private final SecretKey secret;

    public AccessTokenGenerator(JwtConfig jwtConfig) {
        this.secret = Keys.hmacShaKeyFor(jwtConfig.secret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(User user, long expirationMillis) {
        if (user == null || user.getId() == null || user.getEmail() == null) {
            throw new IllegalArgumentException("User id and email are required to generate token");
        }

        Role primaryRole = user.getRoles().stream()
                .filter(role -> !role.isDeleted())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("User has no active roles assigned"));

        long currentTimeMillis = System.currentTimeMillis();

        return Jwts.builder()
                .subject(user.getId().toString())
                .claim("email", user.getEmail())
                .claim("role", primaryRole.getName())
                .issuedAt(new Date(currentTimeMillis))
                .expiration(new Date(currentTimeMillis + expirationMillis))
                .signWith(secret)
                .compact();
    }

    public boolean isAccessTokenValid(String token) {
        try {
            Jws<Claims> claimsJws = Jwts.parser()
                    .verifyWith(secret)
                    .build()
                    .parseSignedClaims(token);

            return !claimsJws.getPayload().getExpiration().before(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            throw new JwtException("Expired or invalid JWT token");
        }
    }

    public String getUsername(String token) {
        return getClaimFromToken(token, Claims::getSubject);
    }

    private <T> T getClaimFromToken(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = Jwts.parser()
                .verifyWith(secret)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return claimsResolver.apply(claims);
    }

}
