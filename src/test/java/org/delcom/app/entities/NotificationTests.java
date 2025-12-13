package org.delcom.app.entities;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class NotificationTest {

    @Test
    void testGettersAndSetters() {
        // Setup data
        User user = new User();
        user.setId(UUID.randomUUID());
        String message = "Hello World";
        UUID id = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();

        // 1. Test Constructor Kosong
        Notification notif = new Notification();
        
        // 2. Test Setter
        notif.setId(id);
        notif.setMessage(message);
        notif.setUser(user);
        notif.setRead(true);
        notif.setCreatedAt(now);

        // 3. Test Getter (Ini yang membuat baris merah jadi hijau)
        assertEquals(id, notif.getId());
        assertEquals(message, notif.getMessage());
        assertEquals(user, notif.getUser());
        assertTrue(notif.isRead());
        assertEquals(now, notif.getCreatedAt());
    }

    @Test
    void testConstructorWithArgs() {
        // Test Constructor dengan parameter
        User user = new User();
        String msg = "Test Msg";
        
        Notification notif = new Notification(user, msg);

        assertEquals(user, notif.getUser());
        assertEquals(msg, notif.getMessage());
        assertFalse(notif.isRead()); // Default false
    }
}