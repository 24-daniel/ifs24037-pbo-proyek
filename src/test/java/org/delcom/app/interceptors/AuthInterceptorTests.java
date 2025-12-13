package org.delcom.app.interceptors;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.delcom.app.configs.AuthContext;
import org.delcom.app.entities.User;
import org.delcom.app.services.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthInterceptorTest {

    @Mock
    private AuthContext authContext;

    @Mock
    private UserService userService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private Authentication authentication;

    @Mock
    private SecurityContext securityContext;

    @InjectMocks
    private AuthInterceptor interceptor;

    // --- 1. TEST SUKSES (Happy Path) ---
    @Test
    void testPreHandle_AuthenticatedUser() throws Exception {
        // Setup Security Context
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        
        // Kondisi IF terpenuhi semua
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("test@email.com");
        
        // User ditemukan di DB
        User user = new User();
        when(userService.getUserByEmail("test@email.com")).thenReturn(user);

        boolean result = interceptor.preHandle(request, response, new Object());

        assertTrue(result);
        verify(authContext).setAuthUser(user); // Pastikan user diset
    }

    // --- 2. TEST BELUM LOGIN (Authentication Null) ---
    @Test
    void testPreHandle_AuthenticationNull() throws Exception {
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(null);

        boolean result = interceptor.preHandle(request, response, new Object());

        assertTrue(result);
        verifyNoInteractions(userService); // Tidak boleh cari user
        verifyNoInteractions(authContext);
    }

    // --- 3. TEST BELUM TERAUTENTIKASI (IsAuthenticated False) ---
    @Test
    void testPreHandle_NotAuthenticated() throws Exception {
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(false); // <--- False

        boolean result = interceptor.preHandle(request, response, new Object());

        assertTrue(result);
        verifyNoInteractions(userService);
    }

    // --- 4. TEST ANONYMOUS USER (Tamu) ---
    @Test
    void testPreHandle_AnonymousUser() throws Exception {
        SecurityContextHolder.setContext(securityContext);
        
        // Buat objek Anonymous Token
        AnonymousAuthenticationToken anonymousToken = mock(AnonymousAuthenticationToken.class);
        when(securityContext.getAuthentication()).thenReturn(anonymousToken);
        when(anonymousToken.isAuthenticated()).thenReturn(true);

        boolean result = interceptor.preHandle(request, response, new Object());

        assertTrue(result);
        verifyNoInteractions(userService); // Tamu tidak punya data di DB
    }

    // --- 5. TEST USER TIDAK ADA DI DB (User Null) ---
    @Test
    void testPreHandle_UserNotFoundInDB() throws Exception {
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("ghost@email.com");

        // Mock DB return null
        when(userService.getUserByEmail("ghost@email.com")).thenReturn(null);

        boolean result = interceptor.preHandle(request, response, new Object());

        assertTrue(result);
        verify(authContext, never()).setAuthUser(any()); // Jangan set jika user null
    }
}