package org.delcom.app.entities;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    // --- 1. TEST CONSTRUCTOR DEFAULT & SETTER/GETTER ---
    @Test
    void testGettersAndSetters() {
        User user = new User();
        UUID id = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();

        user.setId(id);
        user.setName("Budi");
        user.setEmail("budi@test.com");
        user.setPassword("secret"); // Menghijaukan setPassword
        user.setRole("ADMIN");
        
        // Manual set untuk CreatedAt/UpdatedAt karena Unit Test tidak otomatis isi
        // Kita gunakan Reflection atau method package-private jika bisa diakses
        // Tapi jika method getCreatedAt/getUpdatedAt hanya getter, kita cukup panggil getternya.
        // Jika ada setter, panggil setter-nya.
        // Karena di User.java field created_at/updated_at private dan tidak ada setter publik (biasanya),
        // kita tes lewat method Lifecycle onCreate/onUpdate.
        
        assertEquals(id, user.getId());
        assertEquals("Budi", user.getName());
        assertEquals("budi@test.com", user.getEmail());
        assertEquals("secret", user.getPassword()); // Menghijaukan getPassword
        assertEquals("ADMIN", user.getRole());
        assertEquals("Budi", user.toString());
    }

    // --- 2. TEST CONSTRUCTOR FULL ---
    @Test
    void testConstructorFull() {
        User user = new User("Ani", "ani@test.com", "pass123", "STAFF");
        assertEquals("Ani", user.getName());
        assertEquals("ani@test.com", user.getEmail());
        assertEquals("pass123", user.getPassword());
        assertEquals("STAFF", user.getRole());
    }

    // --- 3. TEST CONSTRUCTOR PARSIAL (Email, Pass) ---
    // Menghijaukan baris 46-48
    @Test
    void testConstructorPartial() {
        User user = new User("partial@test.com", "passPartial");
        assertEquals("", user.getName()); // Karena di constructor di-set ""
        assertEquals("partial@test.com", user.getEmail());
        assertEquals("passPartial", user.getPassword());
        assertEquals("MAHASISWA", user.getRole()); // Default
    }

    // --- 4. TEST LIFECYCLE METHOD (PrePersist - Create) ---
    // Menghijaukan baris 79-84
    @Test
    void testOnCreate() {
        User user = new User();
        user.setRole(null); // Force role null

        // Panggil manual karena tidak lewat JPA
        user.onCreate();

        assertNotNull(user.getCreatedAt()); // Menghijaukan getCreatedAt
        assertNotNull(user.getUpdatedAt());
        assertEquals("MAHASISWA", user.getRole()); // Cek default role logic
    }

    @Test
    void testOnCreate_ExistingRole() {
        User user = new User();
        user.setRole("ADMIN");

        user.onCreate();

        assertEquals("ADMIN", user.getRole()); // Role tidak boleh berubah
    }

    // --- 5. TEST LIFECYCLE METHOD (PreUpdate - Update) ---
    // Menghijaukan baris 88-90
    @Test
    void testOnUpdate() {
        User user = new User();
        user.onCreate(); // Init awal
        LocalDateTime created = user.getCreatedAt();
        
        // Simulasi jeda waktu (opsional, biar beda detiknya)
        try { Thread.sleep(10); } catch (InterruptedException e) {}

        user.onUpdate();

        assertNotNull(user.getUpdatedAt()); // Menghijaukan getUpdatedAt
        // UpdatedAt harusnya lebih baru atau sama dengan CreatedAt
        assertFalse(user.getUpdatedAt().isBefore(created));
    }
}