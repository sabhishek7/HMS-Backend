package com.abhishek.hospitalManagement.auth;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {

    // Reads jwt.secret from application.properties
    @Value("${jwt.secret}")
    private String secretKey;

    // Reads jwt.expiration from application.properties
    @Value("${jwt.expiration}")
    private long jwtExpiration;

    // ── Public Methods ───────────────────────────────────────

    // Generate token for a user (called during login)
    public String generateToken(UserDetails userDetails) {
        Map<String, Object> extraClaims = new HashMap<>();
        // Add role to token payload
        extraClaims.put("role",
            userDetails.getAuthorities().iterator().next().getAuthority());
        return buildToken(extraClaims, userDetails);
    }

    // Check if token is valid AND belongs to this user
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return username.equals(userDetails.getUsername())
                && !isTokenExpired(token);
    }

    // Extract username from token (called in JwtAuthFilter)
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
        // Claims::getSubject → reads "sub" field from payload
    }

    // ── Private Helpers ──────────────────────────────────────

    private String buildToken(Map<String, Object> extraClaims,
                               UserDetails userDetails) {
        return Jwts.builder()
                .claims(extraClaims)          // role etc
                .subject(userDetails.getUsername()) // "sub" = username
                .issuedAt(new Date())         // when token was created
                .expiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(getSignInKey())      // sign with secret key
                .compact();                   // build the string
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    // Generic method to extract any claim from token
    private <T> T extractClaim(String token,
                                Function<Claims, T> claimsResolver) {
        Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSignInKey())   // verify signature
                .build()
                .parseSignedClaims(token)
                .getPayload();               // get the payload part
    }

    private SecretKey getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}