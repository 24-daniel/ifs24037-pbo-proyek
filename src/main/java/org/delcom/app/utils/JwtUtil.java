package org.delcom.app.utils;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import java.util.UUID;

import javax.crypto.SecretKey;

public class JwtUtil {

    // Kunci rahasia (Sebaiknya nanti dipindah ke application.properties jika sudah production)
    private static final String SECRET_KEY = "NghR8fQn5O6V2z7VwpvQkDELCOMXoCYQbQZjx3xWUpPfw5i9L8RrGg==";
    private static final long EXPIRATION_TIME = 1000 * 60 * 60 * 2; // 2 jam
    private static final SecretKey key = Keys.hmacShaKeyFor(SECRET_KEY.getBytes());

    public static SecretKey getKey() {
        return key;
    }

    // UPDATE: Menambahkan parameter role
    public static String generateToken(UUID userId, String role) {
        return Jwts.builder()
                .subject(userId.toString())
                .claim("role", role) // Menyimpan role di dalam token
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(key)
                .compact();
    }

    public static UUID extractUserId(String token) {
        try {
            Claims claims = parseToken(token);
            return UUID.fromString(claims.getSubject());
        } catch (Exception e) {
            return null;
        }
    }

    // BARU: Method untuk mengambil Role dari token
    public static String extractRole(String token) {
        try {
            Claims claims = parseToken(token);
            return claims.get("role", String.class);
        } catch (Exception e) {
            return null;
        }
    }

    private static Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Validasi token
     */
    public static boolean validateToken(String token, boolean ignoreExpired) {
        try {
            parseToken(token);
            return true; // valid
        } catch (ExpiredJwtException e) {
            return ignoreExpired;
        } catch (Exception e) {
            return false; // token invalid
        }
    }
}