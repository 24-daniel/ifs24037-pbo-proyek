package org.delcom.app.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RegisterFormTest {
    @Test
    void testDto() {
        RegisterForm form = new RegisterForm();
        form.setName("Name");
        form.setEmail("email");
        form.setPassword("pass");
        form.setRole("ROLE");

        assertEquals("Name", form.getName());
        assertEquals("pass", form.getPassword());
    }
}