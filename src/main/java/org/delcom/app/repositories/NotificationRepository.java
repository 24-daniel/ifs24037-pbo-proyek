package org.delcom.app.repositories;

import org.delcom.app.entities.Notification;
import org.delcom.app.entities.User; // <--- JANGAN LUPA IMPORT USER
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    // GANTI JADI INI:
    // Kita cari berdasarkan OBJECT User, bukan ID-nya. Lebih aman.
    List<Notification> findByUserOrderByCreatedAtDesc(User user);

}