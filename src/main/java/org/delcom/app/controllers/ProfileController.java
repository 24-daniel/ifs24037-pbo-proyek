package org.delcom.app.controllers;

import org.delcom.app.entities.User;
import org.delcom.app.repositories.NotificationRepository;
import org.delcom.app.repositories.UserRepository; // 1. Import Repo User
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal; // 2. Import Principal (Kartu Login)

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository; // 3. Tambahkan ini

    // 4. Masukkan ke Constructor
    public ProfileController(NotificationRepository notificationRepository, UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String myProfile(Model model, Principal principal) {
        // Cek login (Safety)
        if (principal == null) return "redirect:/auth/login";

        // 5. SOLUSI UTAMA:
        // Ambil data User ASLI dari database berdasarkan email login
        // findFirstByEmail adalah method bawaan UserRepository Anda
        User user = userRepository.findFirstByEmail(principal.getName()).orElse(null);

        // Kirim data user asli (yang punya ID) ke HTML
        model.addAttribute("user", user);
        
        // Sekarang aman, karena 'user' di sini punya ID yang valid
        if (user != null) {
            model.addAttribute("notifications", notificationRepository.findByUserOrderByCreatedAtDesc(user));
        }
        
        return "pages/profile";
    }
}