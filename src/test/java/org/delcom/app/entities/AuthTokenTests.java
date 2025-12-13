package org.delcom.app.entities;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AuthTokenTest {

    @Test
    void testGettersAndSetters() {
        // 1. Setup Data Dummy
        UUID tokenId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        String tokenString = "sample-token-123";
        LocalDateTime now = LocalDateTime.now();

        // 2. Test Constructor Kosong
        AuthToken authToken = new AuthToken();

        // 3. Panggil SEMUA Setter (Menghijaukan baris Setter)
        authToken.setId(tokenId);
        authToken.setUserId(userId);
        authToken.setToken(tokenString);
        
        // Manual trigger onCreate untuk mengisi createdAt (Menghijaukan @PrePersist)
        authToken.onCreate(); 

        // 4. Panggil SEMUA Getter (Menghijaukan baris Getter)
        assertEquals(tokenId, authToken.getId());
        assertEquals(userId, authToken.getUserId());
        assertEquals(tokenString, authToken.getToken());
        assertNotNull(authToken.getCreatedAt());
        
        // Test logika onCreate (jika createdAt sudah ada, tidak ditimpa)
        LocalDateTime createdFirst = authToken.getCreatedAt();
        authToken.onCreate();
        assertEquals(createdFirst, authToken.getCreatedAt());
    }

    @Test
    void testConstructorWithArgs() {
        // Test Constructor dengan parameter (Menghijaukan baris 33-37)
        UUID userId = UUID.randomUUID();
        String tokenString = "token-abc";

        AuthToken authToken = new AuthToken(userId, tokenString);

        assertEquals(userId, authToken.getUserId());
        assertEquals(tokenString, authToken.getToken());
    }
}