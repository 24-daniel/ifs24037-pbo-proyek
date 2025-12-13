package org.delcom.app.utils;

import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    // 1. TEST CONSTRUCTOR (Agar nama class public tercover)
    @Test
    void testConstructor() {
        new JwtUtil();
    }

    // 2. TEST GET KEY
    @Test
    void testGetKey() {
        assertNotNull(JwtUtil.getKey());
    }

    // 3. TEST HAPPY PATH (Sukses)
    @Test
    void testGenerateAndValidate_Success() {
        UUID userId = UUID.randomUUID();
        String role = "ADMIN";

        // Generate
        String token = JwtUtil.generateToken(userId, role);
        assertNotNull(token);

        // Validate (Ignore Expired = false)
        assertTrue(JwtUtil.validateToken(token, false));

        // Extract ID
        assertEquals(userId, JwtUtil.extractUserId(token));

        // Extract Role
        assertEquals(role, JwtUtil.extractRole(token));
    }

    // 4. TEST ERROR PATH (Token Rusak/Format Salah)
    // Menghijaukan catch (Exception e) di extract & validate
    @Test
    void testInvalidToken_Malformed() {
        String invalidToken = "token.yang.salah";

        // Validate -> False
        assertFalse(JwtUtil.validateToken(invalidToken, false));

        // Extract ID -> Null
        assertNull(JwtUtil.extractUserId(invalidToken));

        // Extract Role -> Null
        assertNull(JwtUtil.extractRole(invalidToken));
    }

    // 5. TEST TOKEN EXPIRED (Menghijaukan catch ExpiredJwtException)
    @Test
    void testExpiredToken() {
        // Kita buat token manual yang sudah kadaluarsa (1 detik yang lalu)
        // Menggunakan Key asli dari JwtUtil agar signature-nya valid, tapi waktunya expired
        String expiredToken = Jwts.builder()
                .subject(UUID.randomUUID().toString())
                .expiration(new Date(System.currentTimeMillis() - 1000)) // Expired 1 detik lalu
                .signWith(JwtUtil.getKey())
                .compact();

        // Case A: ignoreExpired = false -> Harus return false (Token ditolak)
        boolean result1 = JwtUtil.validateToken(expiredToken, false);
        assertFalse(result1, "Token expired harusnya tidak valid jika ignoreExpired=false");

        // Case B: ignoreExpired = true -> Harus return true (Masuk catch, return ignoreExpired)
        // INI YANG MEMBUAT BARIS MERAH JADI HIJAU
        boolean result2 = JwtUtil.validateToken(expiredToken, true);
        assertTrue(result2, "Token expired harusnya dianggap valid jika ignoreExpired=true");
    }
}