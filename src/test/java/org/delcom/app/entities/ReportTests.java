package org.delcom.app.entities;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ReportTests {

    // --- 1. TEST GETTERS & SETTERS (Untuk Field Lama & Baru) ---
    @Test
    void testGettersAndSetters() {
        // Setup Data
        UUID id = UUID.randomUUID();
        User reporter = new User();
        User staff = new User();
        String desc = "Lampu mati";
        String loc = "Gedung 9";
        String photo = "img.jpg";
        String status = "DONE";
        String feedback = "Kerja bagus";
        String rejection = "Foto buram";
        Integer rating = 5;

        // Instance Object
        Report report = new Report();

        // Panggil Setter
        report.setId(id);
        report.setDescription(desc);
        report.setLocation(loc);
        report.setEvidencePhotoUrl(photo);
        report.setStatus(status);
        report.setReporter(reporter);
        report.setAssignedStaff(staff);
        
        // Panggil Setter Field Baru (Yang Merah di Gambar)
        report.setRating(rating);
        report.setFeedback(feedback);
        report.setRejectionReason(rejection);

        // Panggil Getter (Assert)
        assertEquals(id, report.getId());
        assertEquals(desc, report.getDescription());
        assertEquals(loc, report.getLocation());
        assertEquals(photo, report.getEvidencePhotoUrl());
        assertEquals(status, report.getStatus());
        assertEquals(reporter, report.getReporter());
        assertEquals(staff, report.getAssignedStaff());
        
        // Assert Field Baru
        assertEquals(rating, report.getRating());
        assertEquals(feedback, report.getFeedback());
        assertEquals(rejection, report.getRejectionReason());
    }

    // --- 2. TEST CONSTRUCTOR PARAMETER ---
    @Test
    void testConstructorWithArgs() {
        User reporter = new User();
        Report report = new Report("Desc", "Loc", reporter);

        assertEquals("Desc", report.getDescription());
        assertEquals("Loc", report.getLocation());
        assertEquals(reporter, report.getReporter());
        assertEquals("PENDING", report.getStatus()); // Default dari constructor
    }

    // --- 3. TEST LIFECYCLE: onCreate (Status Null) ---
    // Menghijaukan: if (status == null) status = "PENDING"
    @Test
    void testOnCreate_StatusNull() {
        Report report = new Report();
        report.setStatus(null); // Paksa null

        report.onCreate(); // Panggil manual

        assertNotNull(report.getCreatedAt());
        assertNotNull(report.getUpdatedAt());
        assertEquals("PENDING", report.getStatus()); // Harus berubah jadi PENDING
    }

    // --- 4. TEST LIFECYCLE: onCreate (Status Ada) ---
    // Menghijaukan sisi ELSE dari Logic IF (Menghilangkan warna Kuning)
    @Test
    void testOnCreate_StatusExists() {
        Report report = new Report();
        report.setStatus("DRAFT"); // Isi status manual

        report.onCreate();

        assertNotNull(report.getCreatedAt());
        assertEquals("DRAFT", report.getStatus()); // Status TIDAK boleh berubah
    }

    // --- 5. TEST LIFECYCLE: onUpdate ---
    // Menghijaukan method onUpdate
    @Test
    void testOnUpdate() {
        Report report = new Report();
        report.onCreate(); // Init awal
        LocalDateTime created = report.getCreatedAt();

        // Simulasi jeda
        try { Thread.sleep(10); } catch (InterruptedException e) {}

        report.onUpdate(); // Update

        assertNotNull(report.getUpdatedAt());
        // UpdatedAt harus beda/baru dari CreatedAt (atau setidaknya sama)
        assertFalse(report.getUpdatedAt().isBefore(created));
        
        // Panggil Getter CreatedAt/UpdatedAt untuk coverage getter
        assertNotNull(report.getCreatedAt());
        assertNotNull(report.getUpdatedAt());
    }
}