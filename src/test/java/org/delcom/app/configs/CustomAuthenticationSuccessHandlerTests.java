package org.delcom.app.configs;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomAuthenticationSuccessHandlerTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private CustomAuthenticationSuccessHandler successHandler;

    // 1. Test Role ADMIN
    @Test
    void testRedirect_Admin() throws Exception {
        doReturn(List.of(new SimpleGrantedAuthority("ADMIN")))
            .when(authentication).getAuthorities();

        successHandler.onAuthenticationSuccess(request, response, authentication);

        verify(response).sendRedirect("/admin/dashboard");
    }

    // 2. Test Role STAFF
    @Test
    void testRedirect_Staff() throws Exception {
        doReturn(List.of(new SimpleGrantedAuthority("STAFF")))
            .when(authentication).getAuthorities();

        successHandler.onAuthenticationSuccess(request, response, authentication);

        verify(response).sendRedirect("/staff/tasks");
    }

    // 3. Test Role MAHASISWA
    @Test
    void testRedirect_Mahasiswa() throws Exception {
        doReturn(List.of(new SimpleGrantedAuthority("MAHASISWA")))
            .when(authentication).getAuthorities();

        successHandler.onAuthenticationSuccess(request, response, authentication);

        verify(response).sendRedirect("/student/reports");
    }

    // 4. TEST DEFAULT (Mengatasi Baris Merah)
    // Skenario: User punya role lain (misal GUEST) atau tidak punya role
    @Test
    void testRedirect_Default() throws Exception {
        // Kita set role "GUEST" (bukan ADMIN/STAFF/MAHASISWA)
        doReturn(List.of(new SimpleGrantedAuthority("GUEST")))
            .when(authentication).getAuthorities();

        successHandler.onAuthenticationSuccess(request, response, authentication);

        // Harus masuk ke else terakhir -> "/"
        verify(response).sendRedirect("/");
    }
}