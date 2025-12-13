package org.delcom.app.views;

import org.delcom.app.dto.RegisterForm;
import org.delcom.app.services.UserService;
import org.delcom.app.utils.ConstUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AuthViewControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UserService userService;

    @InjectMocks
    private AuthViewController controller;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    // ==========================================
    // 1. TEST HALAMAN LOGIN
    // ==========================================

    @Test
    void testLoginPage_Normal() throws Exception {
        // Akses login tanpa parameter error/logout
        mockMvc.perform(get("/auth/login"))
                .andExpect(status().isOk())
                .andExpect(view().name(ConstUtil.TEMPLATE_AUTH_LOGIN))
                .andExpect(model().attributeExists("loginForm"))
                .andExpect(model().attributeDoesNotExist("error"))
                .andExpect(model().attributeDoesNotExist("success"));
    }

    @Test
    void testLoginPage_WithError() throws Exception {
        // Akses login dengan ?error
        // Menghijaukan baris: if (error != null)
        mockMvc.perform(get("/auth/login").param("error", "true"))
                .andExpect(status().isOk())
                .andExpect(view().name(ConstUtil.TEMPLATE_AUTH_LOGIN))
                .andExpect(model().attributeExists("error"));
    }

    @Test
    void testLoginPage_WithLogout() throws Exception {
        // Akses login dengan ?logout
        // Menghijaukan baris: if (logout != null)
        mockMvc.perform(get("/auth/login").param("logout", "true"))
                .andExpect(status().isOk())
                .andExpect(view().name(ConstUtil.TEMPLATE_AUTH_LOGIN))
                .andExpect(model().attributeExists("success"));
    }

    // ==========================================
    // 2. TEST HALAMAN REGISTER
    // ==========================================

    @Test
    void testRegisterPage() throws Exception {
        mockMvc.perform(get("/auth/register"))
                .andExpect(status().isOk())
                .andExpect(view().name(ConstUtil.TEMPLATE_AUTH_REGISTER))
                .andExpect(model().attributeExists("registerForm"));
    }

    // ==========================================
    // 3. TEST PROSES REGISTER (POST)
    // ==========================================

    @Test
    void testRegisterProcess_Success() throws Exception {
        // Simulasi Service Sukses
        doNothing().when(userService).register(any(RegisterForm.class));

        mockMvc.perform(post("/auth/register/post")
                .param("name", "Budi")
                .param("email", "budi@test.com")
                .param("password", "123456")) // Password valid
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/auth/login?success=Registrasi berhasil! Silakan masuk."));
    }

    @Test
    void testRegisterProcess_ValidationFail() throws Exception {
        // Simulasi Input Salah (Email kosong / Password pendek)
        // Menghijaukan baris: if (result.hasErrors())
        mockMvc.perform(post("/auth/register/post")
                .param("name", "Budi")
                .param("email", "format-salah") // Email invalid
                .param("password", "")) // Password kosong
                .andExpect(status().isOk()) // Tidak redirect, tetap di halaman form
                .andExpect(view().name(ConstUtil.TEMPLATE_AUTH_REGISTER))
                .andExpect(model().hasErrors());
    }

    @Test
    void testRegisterProcess_Exception() throws Exception {
        // Simulasi Email Duplikat (Service throw exception)
        // Menghijaukan baris: catch (Exception e)
        doThrow(new RuntimeException("Email sudah terdaftar")).when(userService).register(any(RegisterForm.class));

        mockMvc.perform(post("/auth/register/post")
                .param("name", "Budi")
                .param("email", "ada@test.com")
                .param("password", "123456"))
                .andExpect(status().isOk()) // Kembali ke form
                .andExpect(view().name(ConstUtil.TEMPLATE_AUTH_REGISTER))
                .andExpect(model().attributeExists("error"))
                .andExpect(model().attribute("error", "Email sudah terdaftar"));
    }
}