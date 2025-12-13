package org.delcom.app.configs;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request) {
        // Ambil status code errornya
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);

        if (status != null) {
            int statusCode = Integer.parseInt(status.toString());

            // Jika 404 (Not Found) -> Arahkan ke halaman login atau home
            // Karena user mungkin asal ketik URL
            if(statusCode == 404) {
                return "redirect:/"; 
            }
            
            // Jika 403 (Forbidden) -> Arahkan ke halaman login
            if(statusCode == 403) {
                return "redirect:/auth/login?error=access_denied";
            }
            
            // Jika 500 (Server Error)
            if(statusCode == 500) {
                // Bisa buat file templates/error/500.html jika mau custom
                return "error"; 
            }
        }
        
        // Default error page
        return "error";
    }
}