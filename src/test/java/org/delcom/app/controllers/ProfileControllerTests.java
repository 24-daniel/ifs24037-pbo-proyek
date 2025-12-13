package org.delcom.app.controllers;

import org.delcom.app.entities.User;
import org.delcom.app.repositories.NotificationRepository;
import org.delcom.app.repositories.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.Model;

import java.security.Principal;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfileControllerTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private Model model;
    
    @InjectMocks
    private ProfileController controller;

    // 1. TEST SUKSES (Happy Path)
    // Menguji jalur normal: User login dan datanya ada di database.
    @Test
    void testMyProfile_Success() {
        // Setup Data
        User user = new User();
        Principal principal = mock(Principal.class);
        
        // Mock Behavior
        when(principal.getName()).thenReturn("budi@test.com");
        when(userRepository.findFirstByEmail("budi@test.com")).thenReturn(Optional.of(user));
        when(notificationRepository.findByUserOrderByCreatedAtDesc(user)).thenReturn(Collections.emptyList());

        // Execute
        String view = controller.myProfile(model, principal);

        // Verify
        assertEquals("pages/profile", view);
        verify(model).addAttribute("user", user); // Pastikan user dikirim ke HTML
        verify(model).addAttribute("notifications", Collections.emptyList()); // Pastikan notif dikirim
    }

    // 2. TEST BELUM LOGIN (Principal Null)
    // Menguji baris: if (principal == null) return "redirect:/auth/login";
    @Test
    void testMyProfile_NotLoggedIn() {
        // Execute dengan principal NULL
        String view = controller.myProfile(model, null);

        // Verify Redirect
        assertEquals("redirect:/auth/login", view);
        
        // Pastikan repository TIDAK dipanggil sama sekali
        verifyNoInteractions(userRepository);
        verifyNoInteractions(notificationRepository);
    }

    // 3. TEST USER TIDAK DITEMUKAN (User Null)
    // Menguji baris: .orElse(null) DAN if (user != null)
    // Skenario: User login, tapi datanya terhapus di database (Edge Case)
    @Test
    void testMyProfile_UserNotFoundInDB() {
        Principal principal = mock(Principal.class);
        
        when(principal.getName()).thenReturn("ghost@test.com");
        // Mock DB mengembalikan Empty (User tidak ketemu)
        when(userRepository.findFirstByEmail("ghost@test.com")).thenReturn(Optional.empty());

        // Execute
        String view = controller.myProfile(model, principal);

        // Verify
        assertEquals("pages/profile", view);
        verify(model).addAttribute("user", null); // User null dikirim ke model
        
        // PENTING: Pastikan NotificationRepo TIDAK dipanggil karena user null
        // Ini yang membuat baris if (user != null) jadi hijau
        verify(notificationRepository, never()).findByUserOrderByCreatedAtDesc(any());
    }
}