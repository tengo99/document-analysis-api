package com.longvaca.document_analysis_api.auth.jwt;

import com.longvaca.document_analysis_api.auth.security.CustomUserDetails;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtTokenProvider {

    private final String secret;
    private final long accessTokenExpirationMilliseconds;

    public JwtTokenProvider(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.access-token-expiration-milliseconds}") long accessTokenExpirationMilliseconds
    ) {
        this.secret = secret;
        this.accessTokenExpirationMilliseconds = accessTokenExpirationMilliseconds;
    }

    public String generateAccessToken(Authentication authentication) {
        Date now = new Date();
        Date expiresAt = new Date(now.getTime() + accessTokenExpirationMilliseconds);
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        return Jwts.builder()
                .subject(userDetails.getUsername())
                .claim("userId", userDetails.getUserId())
                .claim("email", userDetails.getEmail())
                .claim("username", userDetails.getDisplayUsername())
                .claim("role", userDetails.getRole())
                .issuedAt(now)
                .expiration(expiresAt)
                .signWith(getSigningKey())
                .compact();
    }

    public long getAccessTokenExpirationMilliseconds() {
        return accessTokenExpirationMilliseconds;
    }

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
}
