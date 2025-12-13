package org.delcom.app.controllers;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.delcom.app.configs.ApiResponse;
import org.delcom.app.configs.AuthContext;
import org.delcom.app.dto.ReportForm;
import org.delcom.app.dto.ReportStatsDTO;
import org.delcom.app.dto.TaskAssignForm;
import org.delcom.app.entities.Report;
import org.delcom.app.entities.User;
import org.delcom.app.services.ReportService;
import org.delcom.app.utils.ConstUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    @Autowired
    private AuthContext authContext;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    // 1. Buat Laporan Baru (Mahasiswa) - Pakai ModelAttribute untuk upload file
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<Report>> createReport(@ModelAttribute ReportForm form) {
        if (!authContext.isAuthenticated()) {
            return ResponseEntity.status(401).body(new ApiResponse<>("fail", "Harap login", null));
        }

        try {
            Report report = reportService.createReport(form, authContext.getAuthUser().getId());
            return ResponseEntity.ok(new ApiResponse<>("success", "Laporan terkirim", report));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new ApiResponse<>("error", e.getMessage(), null));
        }
    }

    // 2. Ambil Semua Laporan (Admin)
    @GetMapping("/admin/all")
    public ResponseEntity<ApiResponse<List<Report>>> getAllReports() {
        // Cek role manual jika tidak pakai Spring Security Annotation
        if (!authContext.getAuthUser().getRole().equals(ConstUtil.ROLE_ADMIN)) {
            return ResponseEntity.status(403).body(new ApiResponse<>("fail", "Akses ditolak", null));
        }
        return ResponseEntity.ok(new ApiResponse<>("success", "Data laporan", reportService.getAllReports()));
    }

    // 3. Ambil Statistik Dashboard (Admin)
    @GetMapping("/admin/stats")
    public ResponseEntity<ApiResponse<ReportStatsDTO>> getStats() {
        return ResponseEntity.ok(new ApiResponse<>("success", "Statistik", reportService.getDashboardStats()));
    }

    // 4. Tugaskan Staff (Admin)
    @PostMapping("/admin/assign")
    public ResponseEntity<ApiResponse<String>> assignStaff(@RequestBody TaskAssignForm form) {
        reportService.assignStaff(form.getReportId(), form.getStaffId());
        return ResponseEntity.ok(new ApiResponse<>("success", "Tugas diberikan", null));
    }

    // 5. Laporan Saya (Mahasiswa)
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<Report>>> getMyReports() {
        User user = authContext.getAuthUser();
        return ResponseEntity.ok(new ApiResponse<>("success", "History Laporan", reportService.getMyReports(user.getId())));
    }

    // 6. Tugas Saya (Staff)
    @GetMapping("/tasks")
    public ResponseEntity<ApiResponse<List<Report>>> getMyTasks() {
        User user = authContext.getAuthUser();
        // Pastikan dia staff
        if (!user.getRole().equals(ConstUtil.ROLE_STAFF) && !user.getRole().equals(ConstUtil.ROLE_ADMIN)) {
             return ResponseEntity.status(403).body(new ApiResponse<>("fail", "Bukan Staff", null));
        }
        return ResponseEntity.ok(new ApiResponse<>("success", "Daftar Tugas", reportService.getMyTasks(user.getId())));
    }

    // 7. Update Status (Staff) - Misal Selesai
    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<String>> updateStatus(@PathVariable UUID id, @RequestParam String status) {
        reportService.updateStatus(id, status);
        return ResponseEntity.ok(new ApiResponse<>("success", "Status diperbarui", null));
    }
}