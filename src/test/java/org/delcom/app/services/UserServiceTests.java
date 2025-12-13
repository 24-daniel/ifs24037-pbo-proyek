package org.delcom.app.services;

import org.delcom.app.dto.RegisterForm;
import org.delcom.app.entities.User;
import org.delcom.app.repositories.UserRepository;
import org.delcom.app.utils.ConstUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    // ========================================================================
    // 1. TEST REGISTRASI (Skenario Sukses)
    // ========================================================================

    @Test
    void testRegister_Success_WithRole() {
        // Skenario 1: Role Diisi "ADMIN" -> Logic IF dilewati (False)
        RegisterForm form = new RegisterForm();
        form.setName("Admin");
        form.setEmail("admin@test.com");
        form.setPassword("password");
        form.setRole("ADMIN");

        when(userRepository.findFirstByEmail(form.getEmail())).thenReturn(Optional.empty());

        userService.register(form);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("ADMIN", captor.getValue().getRole());
    }

    @Test
    void testRegister_Success_DefaultRole_Null() {
        // Skenario 2: Role Null -> Logic IF bagian pertama (role == null) True
        RegisterForm form = new RegisterForm();
        form.setName("Maba");
        form.setEmail("maba@test.com");
        form.setPassword("password");
        form.setRole(null); 

        when(userRepository.findFirstByEmail(form.getEmail())).thenReturn(Optional.empty());

        userService.register(form);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals(ConstUtil.ROLE_MAHASISWA, captor.getValue().getRole());
    }

    @Test
    void testRegister_Success_DefaultRole_EmptyString() {
        // Skenario 3: Role String Kosong "" -> Logic IF bagian kedua (role.isEmpty()) True
        // INI YANG AKAN MENGHIJAUKAN WARNA KUNING DI BARIS 32
        RegisterForm form = new RegisterForm();
        form.setName("Staff");
        form.setEmail("staff@test.com");
        form.setPassword("password");
        form.setRole(""); // String kosong

        when(userRepository.findFirstByEmail(form.getEmail())).thenReturn(Optional.empty());

        userService.register(form);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals(ConstUtil.ROLE_MAHASISWA, captor.getValue().getRole());
    }

    // ========================================================================
    // 2. TEST REGISTRASI GAGAL (Exception)
    // ========================================================================

    @Test
    void testRegister_Fail_DuplicateEmail() {
        // Skenario 4: Email sudah ada -> Masuk IF pertama -> Throw Exception
        // INI YANG AKAN MENGHIJAUKAN BARIS 28 (MERAH)
        RegisterForm form = new RegisterForm();
        form.setEmail("ada@test.com");

        // Mock: Email DITEMUKAN (isPresent = true)
        when(userRepository.findFirstByEmail(anyString())).thenReturn(Optional.of(new User()));

        // Execute & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> userService.register(form));
        
        assertEquals("Email sudah terdaftar. Silakan gunakan email lain.", exception.getMessage());
        
        // Pastikan save TIDAK dipanggil
        verify(userRepository, never()).save(any(User.class));
    }

    // ========================================================================
    // 3. TEST HELPER METHODS
    // ========================================================================

    @Test
    void testGetUserByEmail() {
        String email = "test@test.com";
        User user = new User();
        user.setEmail(email);

        when(userRepository.findFirstByEmail(email)).thenReturn(Optional.of(user));

        User result = userService.getUserByEmail(email);
        assertNotNull(result);
        assertEquals(email, result.getEmail());
    }

    @Test
    void testGetUserById() {
        UUID id = UUID.randomUUID();
        User user = new User();
        user.setId(id);

        when(userRepository.findById(id)).thenReturn(Optional.of(user));

        User result = userService.getUserById(id);
        assertNotNull(result);
        assertEquals(id, result.getId());
    }

    @Test
    void testGetAllStaff() {
        User staff = new User();
        staff.setRole(ConstUtil.ROLE_STAFF);
        
        when(userRepository.findByRole(ConstUtil.ROLE_STAFF)).thenReturn(List.of(staff));

        List<User> result = userService.getAllStaff();
        assertFalse(result.isEmpty());
        assertEquals(ConstUtil.ROLE_STAFF, result.get(0).getRole());
    }

    @Test
    void testFindByUsername() {
        String email = "login@test.com"; 
        User user = new User();
        user.setEmail(email);

        when(userRepository.findFirstByEmail(email)).thenReturn(Optional.of(user));

        User result = userService.findByUsername(email);
        assertNotNull(result);
    }
}