package org.delcom.app.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LoginFormTest {
    @Test
    void testDto() {
        LoginForm form = new LoginForm();
        form.setEmail("test@test.com");
        form.setPassword("123");
        form.setRememberMe(true);

        assertEquals("test@test.com", form.getEmail());
        assertEquals("123", form.getPassword());
        assertTrue(form.isRememberMe());
    }
}