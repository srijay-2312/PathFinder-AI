package com.pathfinder.security;

import com.pathfinder.config.AppProperties;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {
    private final AppProperties properties;
    public JwtService(AppProperties properties) { this.properties = properties; }

    public String generate(UserDetails user) {
        Instant now = Instant.now();
        return Jwts.builder().subject(user.getUsername()).issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(properties.jwtExpirationMs())))
                .signWith(key()).compact();
    }
    public String username(String token) { return Jwts.parser().verifyWith(key()).build().parseSignedClaims(token).getPayload().getSubject(); }
    public boolean valid(String token, UserDetails user) {
        try { return username(token).equalsIgnoreCase(user.getUsername()); } catch (Exception ignored) { return false; }
    }
    private SecretKey key() {
        String secret = properties.jwtSecret();
        byte[] bytes;
        try { bytes = Decoders.BASE64.decode(secret); } catch (Exception ignored) { bytes = secret.getBytes(StandardCharsets.UTF_8); }
        return Keys.hmacShaKeyFor(bytes.length >= 32 ? bytes : java.util.Arrays.copyOf(bytes, 32));
    }
}
