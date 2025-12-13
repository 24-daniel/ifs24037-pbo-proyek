package org.delcom.app.interceptors;

import org.delcom.app.configs.AuthContext;
import org.delcom.app.entities.User;
import org.delcom.app.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private AuthContext authContext;

    @Autowired
    private UserService userService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        
        // 1. Tanya ke Spring Security: "Siapa yang sedang login?"
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // 2. Cek apakah ada user yang login (dan bukan Anonymous/Tamu)
        if (authentication != null 
                && authentication.isAuthenticated() 
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            
            // 3. Ambil email/username dari sesi Spring Security
            String email = authentication.getName();

            // 4. Cari data lengkap User dari Database
            User user = userService.getUserByEmail(email);

            // 5. Masukkan ke AuthContext agar bisa dipakai di Controller
            if (user != null) {
                authContext.setAuthUser(user);
            }
        }

        // 6. Selalu return true. 
        // Kenapa? Karena urusan "Boleh akses atau tidak" sudah diurus SecurityConfig.
        // Tugas file ini cuma "Menyiapkan Data User" jika ada.
        return true; 
    }
}