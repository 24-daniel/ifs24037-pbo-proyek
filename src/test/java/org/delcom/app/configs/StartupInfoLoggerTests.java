package org.delcom.app.configs;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StartupInfoLoggerTests {

    private StartupInfoLogger logger;
    private ApplicationReadyEvent event;
    private ConfigurableEnvironment env;

    @BeforeEach
    void setup() {
        logger = new StartupInfoLogger();
        
        // Setup Mocks Dasar
        event = mock(ApplicationReadyEvent.class);
        ConfigurableApplicationContext context = mock(ConfigurableApplicationContext.class);
        env = mock(ConfigurableEnvironment.class);

        when(event.getApplicationContext()).thenReturn(context);
        when(context.getEnvironment()).thenReturn(env);

        // Setup Default Port & Host agar tidak error
        when(env.getProperty("server.port", "8080")).thenReturn("8080");
        when(env.getProperty("server.address", "localhost")).thenReturn("localhost");
        when(env.getProperty("spring.devtools.livereload.port", "35729")).thenReturn("35729");
    }

    // ==========================================
    // 1. TEST: Context Path NULL & LiveReload TRUE
    // ==========================================
    @Test
    void testLog_NullContextPath_LiveReloadEnabled() {
        // Skenario: contextPath = null -> Harus masuk if (contextPath == null)
        when(env.getProperty("server.servlet.context-path", "/")).thenReturn(null);
        
        // Skenario: LiveReload = true
        when(env.getProperty(eq("spring.devtools.livereload.enabled"), eq(Boolean.class), any()))
                .thenReturn(true);

        // Execute
        logger.onApplicationEvent(event);
    }

    // ==========================================
    // 2. TEST: Context Path SLASH & LiveReload FALSE
    // ==========================================
    @Test
    void testLog_SlashContextPath_LiveReloadDisabled() {
        // Skenario: contextPath = "/" -> Harus masuk else if (contextPath.equals("/"))
        when(env.getProperty("server.servlet.context-path", "/")).thenReturn("/");
        
        // Skenario: LiveReload = false
        when(env.getProperty(eq("spring.devtools.livereload.enabled"), eq(Boolean.class), any()))
                .thenReturn(false);

        // Execute
        logger.onApplicationEvent(event);
    }

    // ==========================================
    // 3. TEST: Context Path CUSTOM (Normal)
    // ==========================================
    @Test
    void testLog_CustomContextPath() {
        // Skenario: contextPath = "/myapp" -> Tidak masuk if/else if, langsung dipakai
        when(env.getProperty("server.servlet.context-path", "/")).thenReturn("/myapp");
        
        // LiveReload false (default)
        when(env.getProperty(eq("spring.devtools.livereload.enabled"), eq(Boolean.class), any()))
                .thenReturn(false);

        // Execute
        logger.onApplicationEvent(event);
    }
}