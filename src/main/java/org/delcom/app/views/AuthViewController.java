package org.delcom.app.views;

import org.delcom.app.dto.RegisterForm;
import org.delcom.app.services.UserService;
import org.delcom.app.utils.ConstUtil;
import org.springframework.stereotype.Controller; // Pakai @Controller (Bukan RestController)
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/auth")
public class AuthViewController {

    private final UserService userService;

    public AuthViewController(UserService userService) {
        this.userService = userService;
    }

    // 1. TAMPILKAN HALAMAN LOGIN
    @GetMapping("/login")
    public String loginPage(Model model, 
                            @RequestParam(value = "error", required = false) String error,
                            @RequestParam(value = "logout", required = false) String logout) {
        
        // Spring Security otomatis menangani proses login POST.
        // Kita hanya perlu menampilkan halamannya saja.
        
        if (error != null) {
            model.addAttribute("error", "Email atau kata sandi salah.");
        }
        if (logout != null) {
            model.addAttribute("success", "Anda berhasil logout.");
        }
        
        // Pastikan Anda punya LoginForm DTO jika html membutuhkannya, 
        // tapi biasanya login form Spring Security cukup pakai name="username" & name="password"
        // tanpa th:object yang ribet.
        
        // Namun untuk menyesuaikan code html login Anda yang pakai th:object="${loginForm}"
        // Kita kirim object kosong (Dummy) agar tidak error
        model.addAttribute("loginForm", new org.delcom.app.dto.LoginForm()); 

        return ConstUtil.TEMPLATE_AUTH_LOGIN;
    }

    // 2. TAMPILKAN HALAMAN REGISTER
    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerForm", new RegisterForm());
        return ConstUtil.TEMPLATE_AUTH_REGISTER;
    }

    // 3. PROSES REGISTER (POST) - Ini yang memperbaiki Error 500 Anda
    @PostMapping("/register/post")
    public String registerProcess(@Valid @ModelAttribute("registerForm") RegisterForm form,
                                  BindingResult result,
                                  Model model) {
        
        // Jika ada input kosong / format email salah
        if (result.hasErrors()) {
            return ConstUtil.TEMPLATE_AUTH_REGISTER;
        }

        try {
            // Panggil Service
            userService.register(form);
            
            // Sukses -> Redirect ke Login
            return "redirect:/auth/login?success=Registrasi berhasil! Silakan masuk.";

        } catch (Exception e) {
            // Gagal (Misal email duplikat) -> Kembali ke form register + pesan error
            model.addAttribute("error", e.getMessage()); // Tampilkan pesan error di HTML
            return ConstUtil.TEMPLATE_AUTH_REGISTER;
        }
    }
}