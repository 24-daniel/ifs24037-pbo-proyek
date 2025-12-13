package org.delcom.app.utils;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ConstUtilTest {

    // --- 1. TEST CONSTANTS (Memastikan nilai tidak berubah) ---
    @Test
    void testConstants() {
        // Test Session Keys
        assertEquals("AUTH_TOKEN", ConstUtil.KEY_AUTH_TOKEN);
        assertEquals("USER_ID", ConstUtil.KEY_USER_ID);
        assertEquals("USER_ROLE", ConstUtil.KEY_USER_ROLE);

        // Test Roles
        assertEquals("ADMIN", ConstUtil.ROLE_ADMIN);
        assertEquals("STAFF", ConstUtil.ROLE_STAFF);
        assertEquals("MAHASISWA", ConstUtil.ROLE_MAHASISWA);

        // Test Status
        assertEquals("PENDING", ConstUtil.STATUS_PENDING);
        assertEquals("IN_PROGRESS", ConstUtil.STATUS_IN_PROGRESS);
        assertEquals("DONE", ConstUtil.STATUS_DONE);
        assertEquals("REJECTED", ConstUtil.STATUS_REJECTED);

        // Test Templates
        assertEquals("pages/auth/login", ConstUtil.TEMPLATE_AUTH_LOGIN);
        assertEquals("pages/auth/register", ConstUtil.TEMPLATE_AUTH_REGISTER);
        assertEquals("pages/dashboard", ConstUtil.TEMPLATE_DASHBOARD);
        assertEquals("pages/report/form", ConstUtil.TEMPLATE_REPORT_FORM);
        assertEquals("pages/report/list", ConstUtil.TEMPLATE_REPORT_LIST);
        assertEquals("pages/staff/tasks", ConstUtil.TEMPLATE_STAFF_TASKS);
    }

    // --- 2. TEST LIST LOKASI (Memastikan tidak kosong) ---
    @Test
    void testCampusLocations() {
        assertNotNull(ConstUtil.CAMPUS_LOCATIONS);
        assertFalse(ConstUtil.CAMPUS_LOCATIONS.isEmpty());
        
        // Cek salah satu isi list untuk memastikan data benar
        assertTrue(ConstUtil.CAMPUS_LOCATIONS.contains("Gedung 9 - Lantai 1"));
    }

    // --- 3. TEST CONSTRUCTOR (Untuk Coverage 100% Class Declaration) ---
    @Test
    void testConstructor() {
        // Memanggil constructor secara manual agar baris "public class ConstUtil" terhitung hijau
        new ConstUtil();
    }
}