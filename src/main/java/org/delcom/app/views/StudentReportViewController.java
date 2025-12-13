package org.delcom.app.views;

import org.delcom.app.dto.ReportForm;
import org.delcom.app.entities.Report;
import org.delcom.app.entities.User;
import org.delcom.app.services.ReportService;
import org.delcom.app.services.UserService; // <--- 1. Pastikan Import ini ada
import org.delcom.app.utils.ConstUtil;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.validation.Valid;
import java.security.Principal; // <--- 2. Import Principal
import java.util.UUID;

@Controller
@RequestMapping("/student")
public class StudentReportViewController {

    private final ReportService reportService;
    private final UserService userService; // <--- 3. Tambahkan UserService

    // Inject UserService di Constructor
    public StudentReportViewController(ReportService reportService, UserService userService) {
        this.reportService = reportService;
        this.userService = userService;
    }

    // Helper method untuk mengambil User dari Principal
    private User getLoggedInUser(Principal principal) {
        if (principal == null) return null;
        return userService.findByUsername(principal.getName());
    }

    // 1. List Laporan Saya
    @GetMapping("/reports")
    public String myReports(Model model, Principal principal) {
        User user = getLoggedInUser(principal);
        if (user == null) return "redirect:/auth/login"; // Cegah NullPointer

        model.addAttribute("reports", reportService.getMyReports(user.getId()));
        return ConstUtil.TEMPLATE_REPORT_LIST;
    }

    // 2. Form Lapor Baru
    @GetMapping("/report/new")
    public String showForm(Model model) {
        model.addAttribute("reportForm", new ReportForm());
        model.addAttribute("locations", ConstUtil.CAMPUS_LOCATIONS); 
        return ConstUtil.TEMPLATE_REPORT_FORM;
    }

    // 3. Proses Simpan Laporan Baru
    @PostMapping("/report/save")
    public String saveReport(@Valid @ModelAttribute("reportForm") ReportForm form, 
                             BindingResult result, 
                             Principal principal, // <--- Ubah jadi Principal
                             RedirectAttributes redirectAttributes,
                             Model model) {
        
        User user = getLoggedInUser(principal);
        if (user == null) return "redirect:/auth/login";

        // Validasi Manual Foto
        if (form.isPhotoEmpty()) {
            result.rejectValue("evidencePhoto", "error.evidencePhoto", "Foto bukti wajib diupload untuk laporan baru.");
        }

        if (result.hasErrors()) {
            model.addAttribute("locations", ConstUtil.CAMPUS_LOCATIONS);
            return ConstUtil.TEMPLATE_REPORT_FORM;
        }

        try {
            reportService.createReport(form, user.getId());
            redirectAttributes.addFlashAttribute("success", "Laporan berhasil dikirim!");
            return "redirect:/student/reports";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Gagal upload: " + e.getMessage());
            return "redirect:/student/report/new";
        }
    }

    // 4. Form Edit
    @GetMapping("/report/edit/{id}")
    public String showEditForm(@PathVariable UUID id, Model model, Principal principal, RedirectAttributes ra) {
        try {
            User user = getLoggedInUser(principal);
            if (user == null) return "redirect:/auth/login";

            Report report = reportService.getReportById(id);

            // Validasi kepemilikan
            if (!report.getReporter().getId().equals(user.getId()) || !ConstUtil.STATUS_PENDING.equals(report.getStatus())) {
                ra.addFlashAttribute("error", "Tidak bisa diedit.");
                return "redirect:/student/reports";
            }

            ReportForm form = new ReportForm();
            form.setDescription(report.getDescription());
            
            // Logika lokasi
            String fullLoc = report.getLocation();
            if (fullLoc != null && fullLoc.contains(", Ruangan: ")) {
                String[] parts = fullLoc.split(", Ruangan: ");
                form.setLocation(parts[0]); 
                form.setRoomName(parts[1]); 
            } else {
                form.setLocation(fullLoc);
            }
            
            model.addAttribute("reportForm", form);
            model.addAttribute("reportId", id); 
            model.addAttribute("currentPhoto", report.getEvidencePhotoUrl()); 
            model.addAttribute("locations", ConstUtil.CAMPUS_LOCATIONS);

            return "pages/report/edit"; 

        } catch (Exception e) {
            ra.addFlashAttribute("error", "Data tidak ditemukan: " + e.getMessage());
            return "redirect:/student/reports";
        }
    }

    // 5. Proses Update Laporan
    @PostMapping("/report/update")
    public String updateReport(@RequestParam UUID reportId,
                               @Valid @ModelAttribute("reportForm") ReportForm form, 
                               BindingResult result,
                               Model model, 
                               Principal principal, // <--- Ubah jadi Principal
                               RedirectAttributes ra) {
        
        User user = getLoggedInUser(principal);
        if (user == null) return "redirect:/auth/login";

        if (result.hasErrors()) {
            model.addAttribute("reportId", reportId);
            model.addAttribute("locations", ConstUtil.CAMPUS_LOCATIONS);
            return "pages/report/edit"; 
        }

        try {
            reportService.editReport(reportId, form, user.getId());
            ra.addFlashAttribute("success", "Laporan berhasil diperbarui!");
            return "redirect:/student/reports";
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Gagal update: " + e.getMessage());
            return "redirect:/student/report/edit/" + reportId;
        }
    }

    // 6. Proses Simpan Rating
    @PostMapping("/report/rate")
    public String saveRating(@RequestParam UUID reportId, 
                             @RequestParam Integer rating, 
                             @RequestParam String feedback, 
                             RedirectAttributes ra) {
        try {
            reportService.giveRating(reportId, rating, feedback);
            ra.addFlashAttribute("success", "Terima kasih atas penilaian Anda!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Gagal memberi rating: " + e.getMessage());
        }
        return "redirect:/student/reports";
    }
}