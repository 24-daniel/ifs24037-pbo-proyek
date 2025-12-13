package org.delcom.app.configs;

import org.delcom.app.entities.User;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AuthContextTest {
    @Test
    void testAuthContext() {
        AuthContext context = new AuthContext();
        assertFalse(context.isAuthenticated());

        User user = new User();
        context.setAuthUser(user);
        
        assertTrue(context.isAuthenticated());
        assertEquals(user, context.getAuthUser());
    }
}