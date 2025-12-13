package org.delcom.app.configs;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomErrorControllerTest {

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private CustomErrorController controller;

    // 1. Test Error 404 (Not Found) -> Redirect ke Home
    @Test
    void testHandleError_404() {
        // Simulasi request membawa status error 404
        when(request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE)).thenReturn(404);

        String viewName = controller.handleError(request);

        assertEquals("redirect:/", viewName);
    }

    // 2. Test Error 403 (Forbidden) -> Redirect ke Login
    @Test
    void testHandleError_403() {
        // Simulasi request membawa status error 403
        when(request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE)).thenReturn(403);

        String viewName = controller.handleError(request);

        assertEquals("redirect:/auth/login?error=access_denied", viewName);
    }

    // 3. Test Error 500 (Internal Server Error) -> Tampilan Error Biasa
    @Test
    void testHandleError_500() {
        // Simulasi request membawa status error 500
        when(request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE)).thenReturn(500);

        String viewName = controller.handleError(request);

        assertEquals("error", viewName);
    }

    // 4. Test Error Lain-lain (Default) -> Tampilan Error Biasa
    @Test
    void testHandleError_Other() {
        // Simulasi error 400 (Bad Request)
        when(request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE)).thenReturn(400);

        String viewName = controller.handleError(request);

        assertEquals("error", viewName);
    }

    // 5. Test Status Null (Tidak ada status error)
    @Test
    void testHandleError_NullStatus() {
        // Simulasi atribut null
        when(request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE)).thenReturn(null);

        String viewName = controller.handleError(request);

        assertEquals("error", viewName);
    }
}