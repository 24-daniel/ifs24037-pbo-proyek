package org.delcom.app.views;

import org.delcom.app.entities.User;
import org.delcom.app.services.ReportService;
import org.delcom.app.services.UserService; 
import org.delcom.app.utils.ConstUtil;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal; 
import java.util.UUID;

@Controller
@RequestMapping("/staff")
public class StaffTaskViewController {

    private final ReportService reportService;
    private final UserService userService; 

    // Inject UserService agar bisa mencari data user yang login
    public StaffTaskViewController(ReportService reportService, UserService userService) {
        this.reportService = reportService;
        this.userService = userService;
    }

    @GetMapping("/tasks")
    public String myTasks(Model model, Principal principal) {
        // Cek login
        if (principal == null) return "redirect:/auth/login";

        // Cari data User lengkap dari database berdasarkan email yang login
        User user = userService.findByUsername(principal.getName());

        // Kirim data ke HTML
        model.addAttribute("tasks", reportService.getMyTasks(user.getId()));
        model.addAttribute("user", user); // Penting agar Navbar tidak error
        
        // Memanggil file HTML di templates/pages/staff/tasks.html
        return ConstUtil.TEMPLATE_STAFF_TASKS; 
    }

    @PostMapping("/report/complete")
    public String completeTask(@RequestParam UUID reportId) {
        reportService.updateStatus(reportId, ConstUtil.STATUS_DONE);
        return "redirect:/staff/tasks";
    }
}