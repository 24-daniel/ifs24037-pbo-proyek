package org.delcom.app.configs;

import org.delcom.app.entities.User;
import org.delcom.app.services.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean; // PENTING: Untuk Mock Service
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when; // PENTING: Untuk mengatur perilaku Mock
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.logout;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // --- PERBAIKAN UTAMA DISINI ---
    // Kita Mock UserService agar Controller tidak NullPointer saat mencari user
    @MockBean 
    private UserService userService; 

    // --- 1. TEST URL PUBLIC ---
    @Test
    void testPublicUrls() throws Exception {
        mockMvc.perform(get("/auth/login")).andExpect(status().isOk());
        mockMvc.perform(get("/auth/register")).andExpect(status().isOk());
    }

    // --- 2. TEST PROTECTED URL (Tanpa Login) ---
    @Test
    void testProtectedUrl_WithoutLogin() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/auth/login"));
    }

    // --- 3. TEST ROLE ADMIN ---
    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void testAdminAccess_WithAdminRole() throws Exception {
        // Setup Mock User agar Dashboard Controller tidak error
        User mockAdmin = new User();
        mockAdmin.setRole("ADMIN");
        when(userService.findByUsername(anyString())).thenReturn(mockAdmin);

        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "staff", authorities = {"STAFF"})
    void testAdminAccess_WithStaffRole() throws Exception {
        // Staff akses halaman Admin -> Forbidden (403)
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isForbidden());
    }

    // --- 4. TEST ROLE STAFF ---
    @Test
    @WithMockUser(username = "staff", authorities = {"STAFF"})
    void testStaffAccess_WithStaffRole() throws Exception {
        // --- PERBAIKAN PENTING ---
        // Siapkan Mock User agar StaffTaskViewController tidak NullPointer
        User mockStaff = new User();
        mockStaff.setId(UUID.randomUUID());
        mockStaff.setRole("STAFF");
        when(userService.findByUsername("staff")).thenReturn(mockStaff);

        // Akses halaman tugas staff
        mockMvc.perform(get("/staff/tasks"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "maba", authorities = {"MAHASISWA"})
    void testStaffAccess_WithMahasiswaRole() throws Exception {
        // Mahasiswa akses halaman staff -> Forbidden (403)
        mockMvc.perform(get("/staff/tasks"))
                .andExpect(status().isForbidden());
    }

    // --- 5. TEST LOGIN FAIL & LOGOUT ---
    @Test
    void testLoginFailure() throws Exception {
        mockMvc.perform(formLogin("/auth/login/post")
                        .user("email", "wrong@email.com")
                        .password("wrongpass"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/auth/login?error=true"));
    }

    @Test
    void testLogout() throws Exception {
        mockMvc.perform(logout("/auth/logout"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/auth/login?logout"));
    }

    // --- 6. TEST PASSWORD ENCODER ---
    @Test
    void testPasswordEncoder() {
        assertNotNull(passwordEncoder);
        String raw = "password";
        String encoded = passwordEncoder.encode(raw);
        assertTrue(passwordEncoder.matches(raw, encoded));
    }
}