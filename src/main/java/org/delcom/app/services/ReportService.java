package org.delcom.app.services;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.delcom.app.dto.ReportForm;
import org.delcom.app.dto.ReportStatsDTO;
import org.delcom.app.entities.Notification;
import org.delcom.app.entities.Report;
import org.delcom.app.entities.User;
import org.delcom.app.repositories.NotificationRepository;
import org.delcom.app.repositories.ReportRepository;
import org.delcom.app.repositories.UserRepository;
import org.delcom.app.utils.ConstUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportService {

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;
    private final NotificationRepository notificationRepository;

    public ReportService(ReportRepository reportRepository, 
                         UserRepository userRepository,
                         FileStorageService fileStorageService,
                         NotificationRepository notificationRepository) {
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
        this.notificationRepository = notificationRepository;
    }

    // --- Helper: Ambil Report by ID ---
    public Report getReportById(UUID id) {
        return reportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Laporan tidak ditemukan"));
    }

    // 1. Buat Laporan Baru (Updated: Gabungkan Lokasi + Ruangan)
    @Transactional
    public Report createReport(ReportForm form, UUID reporterId) throws IOException {
        User reporter = userRepository.findById(reporterId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Upload Foto
        String photoFilename = fileStorageService.storeFile(form.getEvidencePhoto());

        Report report = new Report();
        report.setDescription(form.getDescription());
        
        // --- LOGIKA PENGGABUNGAN LOKASI ---
        // Format: "Gedung X, Ruangan: Y"
        // String ini harus konsisten agar bisa dipisah lagi saat Edit
        String fullLocation = form.getLocation() + ", Ruangan: " + form.getRoomName();
        report.setLocation(fullLocation);
        
        report.setEvidencePhotoUrl(photoFilename);
        report.setStatus(ConstUtil.STATUS_PENDING);
        report.setReporter(reporter);

        return reportRepository.save(report);
    }

    // 2. Edit Laporan (Updated: Gabungkan Lokasi + Ruangan)
    @Transactional
    public void editReport(UUID reportId, ReportForm form, UUID userId) throws IOException {
        Report report = getReportById(reportId);

        // Validasi: Hanya pemilik laporan yang boleh edit
        if (!report.getReporter().getId().equals(userId)) {
            throw new RuntimeException("Anda tidak berhak mengedit laporan ini");
        }

        // Validasi: Hanya bisa edit jika status masih PENDING
        if (!ConstUtil.STATUS_PENDING.equals(report.getStatus())) {
            throw new RuntimeException("Laporan sedang diproses, tidak bisa diedit");
        }

        // 1. Update Deskripsi
        report.setDescription(form.getDescription());
        
        // 2. Update Lokasi (Gabungkan Ulang)
        String fullLocation = form.getLocation() + ", Ruangan: " + form.getRoomName();
        report.setLocation(fullLocation);

        // 3. Cek Checkbox "Hapus Foto"
        if (form.isRemovePhoto()) {
            report.setEvidencePhotoUrl(null);
        }

        // 4. Cek Upload Foto Baru (Ganti Foto)
        if (form.getEvidencePhoto() != null && !form.getEvidencePhoto().isEmpty()) {
            String newPhoto = fileStorageService.storeFile(form.getEvidencePhoto());
            report.setEvidencePhotoUrl(newPhoto);
        }

        reportRepository.save(report);
    }

    // 3. Beri Rating
    @Transactional
    public void giveRating(UUID reportId, Integer rating, String feedback) {
        Report report = getReportById(reportId);

        if (!ConstUtil.STATUS_DONE.equals(report.getStatus())) {
            throw new RuntimeException("Laporan belum selesai, belum bisa dinilai");
        }

        report.setRating(rating);
        report.setFeedback(feedback);
        reportRepository.save(report);
    }

    // 4. Dashboard Stats
    public ReportStatsDTO getDashboardStats() {
        long total = reportRepository.count();
        long pending = reportRepository.countByStatus(ConstUtil.STATUS_PENDING);
        long progress = reportRepository.countByStatus(ConstUtil.STATUS_IN_PROGRESS);
        long done = reportRepository.countByStatus(ConstUtil.STATUS_DONE);

        return new ReportStatsDTO(total, pending, progress, done);
    }

    // 5. Admin: Get All
    public List<Report> getAllReports() {
        return reportRepository.findAllByOrderByCreatedAtDesc();
    }

    // 6. Mahasiswa: Get My Reports
    public List<Report> getMyReports(UUID userId) {
        return reportRepository.findByReporterIdOrderByCreatedAtDesc(userId);
    }

    // 7. Staff: Get My Tasks
    public List<Report> getMyTasks(UUID staffId) {
        return reportRepository.findByAssignedStaffId(staffId);
    }

    // 8. Admin: Assign Staff
    @Transactional
    public void assignStaff(UUID reportId, UUID staffId) {
        Report report = getReportById(reportId);
        
        User staff = userRepository.findById(staffId)
                .orElseThrow(() -> new RuntimeException("Staff tidak ditemukan"));

        report.setAssignedStaff(staff);
        report.setStatus(ConstUtil.STATUS_IN_PROGRESS); 
        reportRepository.save(report);

        // Notifikasi
        createNotification(report.getReporter(), 
            "Laporan Anda di " + report.getLocation() + " sedang diproses oleh petugas " + staff.getName());
        createNotification(staff, 
            "Tugas Baru: " + report.getDescription() + " di " + report.getLocation());
    }

    // 9. Staff/Admin: Update Status
    @Transactional
    public void updateStatus(UUID reportId, String newStatus) {
        Report report = getReportById(reportId);
        
        report.setStatus(newStatus);
        reportRepository.save(report);

        // Notifikasi
        String msg = "Status laporan Anda di " + report.getLocation() + " berubah menjadi: " + newStatus;
        if (ConstUtil.STATUS_DONE.equals(newStatus)) {
            msg = "Laporan Anda di " + report.getLocation() + " telah SELESAI. Silakan beri penilaian.";
        }
        createNotification(report.getReporter(), msg);
    }

    // 10. Admin: Tolak Laporan
    @Transactional
    public void rejectReport(UUID reportId, String reason) {
        Report report = getReportById(reportId);

        report.setStatus("REJECTED"); 
        report.setRejectionReason(reason);
        reportRepository.save(report);

        // Notifikasi
        createNotification(report.getReporter(), 
            "Laporan Anda DITOLAK. Alasan: " + reason);
    }

    // Helper: Buat Notifikasi
    private void createNotification(User user, String message) {
        Notification notif = new Notification(user, message);
        notificationRepository.save(notif);
    }
}