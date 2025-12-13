package org.delcom.app.repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.delcom.app.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    
    // Login: Cari user berdasarkan email
    Optional<User> findFirstByEmail(String email);

    // Manajemen Tugas: Cari user berdasarkan Role (misal: ambil semua "STAFF")
    List<User> findByRole(String role);
}