package org.delcom.app.views;

import org.delcom.app.dto.TaskAssignForm;
import org.delcom.app.entities.User;
import org.delcom.app.services.ReportService;
import org.delcom.app.services.UserService;
import org.delcom.app.utils.ConstUtil;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
// @PreAuthorize("hasAuthority('ADMIN')") // Aktifkan jika SecurityConfig sudah benar
public class DashboardViewController {

    private final ReportService reportService;
    private final UserService userService;

    public DashboardViewController(ReportService reportService, UserService userService) {
        this.reportService = reportService;
        this.userService = userService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, @AuthenticationPrincipal User user) {
        // Ambil data statistik
        model.addAttribute("stats", reportService.getDashboardStats());
        
        // Ambil semua laporan untuk tabel
        model.addAttribute("reports", reportService.getAllReports());
        
        // Ambil list staff untuk dropdown assign
        model.addAttribute("staffList", userService.getAllStaff());
        
        // Form kosong untuk assign task
        model.addAttribute("assignForm", new TaskAssignForm());

        return ConstUtil.TEMPLATE_DASHBOARD; // Pastikan file html ada di templates/pages/dashboard.html
    }

    @PostMapping("/assign")
    public String assignTask(@ModelAttribute TaskAssignForm form, RedirectAttributes redirectAttributes) {
        try {
            reportService.assignStaff(form.getReportId(), form.getStaffId());
            redirectAttributes.addFlashAttribute("success", "Tugas berhasil diberikan ke staff.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Gagal: " + e.getMessage());
        }
        return "redirect:/admin/dashboard";
    }
}