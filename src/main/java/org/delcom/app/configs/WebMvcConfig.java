package org.delcom.app.configs;

import org.delcom.app.interceptors.AuthInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private AuthInterceptor authInterceptor;

    @Value("${app.upload.dir:./uploads}")
    private String uploadDir;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Jika Anda masih ingin pakai AuthInterceptor untuk logic custom
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**") // Terapkan global jika perlu
                .excludePathPatterns("/auth/**", "/static/**", "/css/**", "/js/**", "/uploads/**", "/error");
    }

    // KONFIGURASI PENTING UNTUK GAMBAR
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Mapping URL /uploads/** ke folder fisik di komputer Anda
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadDir + "/");
                
        // Pastikan static resources bawaan tetap jalan
        registry.addResourceHandler("/static/**")
                .addResourceLocations("classpath:/static/");
    }
}