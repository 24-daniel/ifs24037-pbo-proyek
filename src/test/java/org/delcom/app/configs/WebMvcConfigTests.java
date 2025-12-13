package org.delcom.app.configs;

import org.delcom.app.interceptors.AuthInterceptor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.servlet.config.annotation.InterceptorRegistration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WebMvcConfigTest {

    @Mock AuthInterceptor authInterceptor;
    @Mock InterceptorRegistry interceptorRegistry;
    @Mock ResourceHandlerRegistry resourceRegistry;
    @Mock InterceptorRegistration registration;
    @Mock ResourceHandlerRegistration resourceRegistration;

    @InjectMocks WebMvcConfig webMvcConfig;

    @Test
    void testAddInterceptors() {
        when(interceptorRegistry.addInterceptor(any())).thenReturn(registration);
        when(registration.addPathPatterns(anyString())).thenReturn(registration);
        
        webMvcConfig.addInterceptors(interceptorRegistry);
        verify(interceptorRegistry).addInterceptor(authInterceptor);
    }

    @Test
    void testAddResourceHandlers() {
        when(resourceRegistry.addResourceHandler(anyString())).thenReturn(resourceRegistration);
        when(resourceRegistration.addResourceLocations(anyString())).thenReturn(resourceRegistration);

        webMvcConfig.addResourceHandlers(resourceRegistry);
        verify(resourceRegistry, atLeastOnce()).addResourceHandler("/uploads/**");
    }
}