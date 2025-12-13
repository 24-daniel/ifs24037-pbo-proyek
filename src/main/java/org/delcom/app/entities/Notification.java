package org.delcom.app.entities;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String message; 

    private boolean isRead = false; 

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user; 

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
    
    // --- CONSTRUCTORS ---
    public Notification() {}
    
    public Notification(User user, String message) {
        this.user = user;
        this.message = message;
    }

    // --- GETTERS & SETTERS MANUAL (Supaya Thymeleaf pasti bisa baca) ---
    
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}