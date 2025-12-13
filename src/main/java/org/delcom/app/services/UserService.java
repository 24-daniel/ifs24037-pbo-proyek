package org.delcom.app.services;

import org.delcom.app.dto.RegisterForm;
import org.delcom.app.entities.User;
import org.delcom.app.repositories.UserRepository;
import org.delcom.app.utils.ConstUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // 1. LOGIKA REGISTRASI
    @Transactional
    public void register(RegisterForm form) {
        if (userRepository.findFirstByEmail(form.getEmail()).isPresent()) {
            throw new RuntimeException("Email sudah terdaftar. Silakan gunakan email lain.");
        }

        String role = form.getRole();
        if (role == null || role.isEmpty()) {
            role = ConstUtil.ROLE_MAHASISWA;
        }

        String encodedPassword = passwordEncoder.encode(form.getPassword());
        User user = new User(form.getName(), form.getEmail(), encodedPassword, role);
        userRepository.save(user);
    }

    // 2. HELPER: CARI USER BY EMAIL
    public User getUserByEmail(String email) {
        return userRepository.findFirstByEmail(email).orElse(null);
    }

    // 3. HELPER: CARI USER BY ID
    public User getUserById(UUID id) {
        return userRepository.findById(id).orElse(null);
    }

    // 4. GET ALL STAFF
    public List<User> getAllStaff() {
        return userRepository.findByRole(ConstUtil.ROLE_STAFF);
    }

    // ==========================================================
    // 5. TAMBAHAN PENTING (Agar Controller Tidak Error)
    // ==========================================================
    public User findByUsername(String username) {
        // Karena aplikasi ini login pakai Email, maka "username" dari Spring Security 
        // sebenarnya berisi Email. Jadi kita cari pakai method findFirstByEmail.
        return userRepository.findFirstByEmail(username).orElse(null);
    }
}