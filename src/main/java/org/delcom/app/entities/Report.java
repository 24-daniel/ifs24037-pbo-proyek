package org.delcom.app.entities;

import java.time.LocalDateTime;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import jakarta.persistence.*;

@Entity
@Table(name = "reports")
// Menambahkan field baru ke urutan JSON
@JsonPropertyOrder({ "id", "description", "location", "status", "rating", "feedback", "rejectionReason", "evidencePhotoUrl", "reporter", "assignedStaff", "createdAt" })
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Report {

    @Id
    @GeneratedValue(generator = "UUID")
    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "uuid")
    private UUID id;

    @Column(name = "description", nullable = false)
    private String description; 

    @Column(name = "location", nullable = false)
    private String location; 

    @Column(name = "evidence_photo_url")
    private String evidencePhotoUrl; 

    @Column(name = "status", nullable = false)
    private String status; 

    // === TAMBAHAN BARU UNTUK FITUR MAHASISWA ===
    
    @Column(name = "rating")
    private Integer rating; // Nilai 1-5 (Null jika belum dinilai)

    @Column(name = "feedback", columnDefinition = "TEXT")
    private String feedback; // Komentar/Ulasan mahasiswa untuk petugas

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason; // Alasan jika laporan ditolak admin

    // ===========================================

    @ManyToOne
    @JoinColumn(name = "reporter_id", nullable = false)
    private User reporter;

    @ManyToOne
    @JoinColumn(name = "assigned_staff_id")
    private User assignedStaff;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // ======= Constructors =======
    public Report() {}

    public Report(String description, String location, User reporter) {
        this.description = description;
        this.location = location;
        this.reporter = reporter;
        this.status = "PENDING";
    }

    // ======= Getters & Setters =======
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getEvidencePhotoUrl() { return evidencePhotoUrl; }
    public void setEvidencePhotoUrl(String evidencePhotoUrl) { this.evidencePhotoUrl = evidencePhotoUrl; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    // Getter Setter untuk Field Baru
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
    // ----------------------------

    public User getReporter() { return reporter; }
    public void setReporter(User reporter) { this.reporter = reporter; }

    public User getAssignedStaff() { return assignedStaff; }
    public void setAssignedStaff(User assignedStaff) { this.assignedStaff = assignedStaff; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) status = "PENDING";
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}