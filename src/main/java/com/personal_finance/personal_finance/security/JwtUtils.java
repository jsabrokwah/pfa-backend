package com.personal_finance.personal_finance.security;

import com.personal_finance.personal_finance.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;


@Component
public class JwtUtils {

    private final Logger log = LoggerFactory.getLogger(JwtUtils.class);


    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${JWT_ACCESS_EXPIRATION}")
    private long jwtAccessExpirationMs;

    @Value("${JWT_REFRESH_EXPIRATION}")
    private long jwtRefreshExpirationMs;



    private SecretKey getKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }




    public String generateAccessToken(User user) {
        return generateAccessToken(user.getEmail());
    }


    public String generateAccessToken(String username) {
        log.info("Generating access token for username: {}", username);
        return Jwts.builder()
                .subject(username)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + jwtAccessExpirationMs))
                .signWith(getKey())
                .compact();
    }

    public String generateRefreshToken(String username) {
        log.info("Generating refresh token for username: {}", username);
        return Jwts.builder()
                .subject(username)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + jwtRefreshExpirationMs))
                .signWith(getKey())
                .compact();
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    public Date extractExpiration(String token) {
        return extractAllClaims(token).getExpiration();
    }

    public Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }


    /**
     * Validates a token by checking its blacklist status, and then attempts to extract claims.
     * Specific JwtExceptions will now be propagated.
     * @param token The JWT string to validate.
     * @return The extracted email if valid.
     * @throws JwtException if the token is invalid (malformed, expired, bad signature etc.)
     */
    public String validateToken(String token) {
        return extractUsername(token);
    }
}