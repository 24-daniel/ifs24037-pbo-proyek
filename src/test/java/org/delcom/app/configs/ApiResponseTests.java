package org.delcom.app.configs;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ApiResponseTest {
    @Test
    void testApiResponse() {
        String data = "Test Data";
        ApiResponse<String> response = new ApiResponse<>("success", "message", data);

        assertEquals("success", response.getStatus());
        assertEquals("message", response.getMessage());
        assertEquals("Test Data", response.getData());
    }
}