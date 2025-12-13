package org.delcom.app.repositories;

import java.util.List;
import java.util.UUID;

import org.delcom.app.entities.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReportRepository extends JpaRepository<Report, UUID> {

    // ================= TRACKING (Untuk Mahasiswa) =================
    // Mencari semua laporan yang dibuat oleh user tertentu (History User)
    // Diurutkan dari yang terbaru (OrderByCreatedAtDesc)
    List<Report> findByReporterIdOrderByCreatedAtDesc(UUID reporterId);

    // ================= MANAJEMEN TUGAS (Untuk Staff) =================
    // Mencari laporan yang ditugaskan ke staff tertentu
    // Filter status yang belum selesai (Opsional, tapi berguna agar list tidak penuh sampah)
    List<Report> findByAssignedStaffId(UUID staffId);
    
    // Atau jika ingin spesifik cari tugas yang BELUM selesai milik staff:
    List<Report> findByAssignedStaffIdAndStatusNot(UUID staffId, String status);

    // ================= DASHBOARD ANALITIK (Untuk Admin) =================
    // Menghitung jumlah laporan berdasarkan status (misal: PENDING, DONE)
    long countByStatus(String status);

    // Mengambil semua laporan urut dari terbaru (Untuk Admin memantau)
    List<Report> findAllByOrderByCreatedAtDesc();
}