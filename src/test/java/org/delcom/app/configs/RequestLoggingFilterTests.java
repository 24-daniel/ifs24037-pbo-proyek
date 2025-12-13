package org.delcom.app.configs;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RequestLoggingFilterTests {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain chain;
    
    @InjectMocks
    private RequestLoggingFilter filter;

    // --- 1. TEST STATUS 200 (HIJAU) ---
    @Test
    void testDoFilter_Status200() throws ServletException, IOException {
        when(request.getRequestURI()).thenReturn("/api/success");
        when(request.getMethod()).thenReturn("GET");
        when(response.getStatus()).thenReturn(200);

        filter.doFilterInternal(request, response, chain);

        verify(chain).doFilter(request, response);
    }

    // --- 2. TEST STATUS 400 (KUNING) ---
    @Test
    void testDoFilter_Status400() throws ServletException, IOException {
        when(request.getRequestURI()).thenReturn("/api/bad-request");
        when(request.getMethod()).thenReturn("POST");
        when(response.getStatus()).thenReturn(400);

        filter.doFilterInternal(request, response, chain);

        verify(chain).doFilter(request, response);
    }

    // --- 3. TEST STATUS 500 (MERAH) ---
    @Test
    void testDoFilter_Status500() throws ServletException, IOException {
        when(request.getRequestURI()).thenReturn("/api/error");
        when(request.getMethod()).thenReturn("DELETE");
        when(response.getStatus()).thenReturn(500);

        filter.doFilterInternal(request, response, chain);

        verify(chain).doFilter(request, response);
    }

    // --- 4. TEST STATUS LAIN / INFORMATIONAL (CYAN) ---
    @Test
    void testDoFilter_Status100() throws ServletException, IOException {
        // Status di bawah 200 (misal 100 Continue)
        when(request.getRequestURI()).thenReturn("/api/info");
        when(request.getMethod()).thenReturn("HEAD");
        when(response.getStatus()).thenReturn(100);

        filter.doFilterInternal(request, response, chain);

        verify(chain).doFilter(request, response);
    }

    // --- 5. TEST URL EXCLUDED (.well-known) ---
    @Test
    void testDoFilter_ExcludedUrl() throws ServletException, IOException {
        // URL yang dimulai dengan /.well-known tidak boleh diprint
        when(request.getRequestURI()).thenReturn("/.well-known/acme-challenge");
        when(request.getMethod()).thenReturn("GET");
        when(response.getStatus()).thenReturn(200);

        filter.doFilterInternal(request, response, chain);

        // Pastikan chain tetap jalan, tapi log tidak diprint (ini diverifikasi manual lewat coverage)
        verify(chain).doFilter(request, response);
    }
}