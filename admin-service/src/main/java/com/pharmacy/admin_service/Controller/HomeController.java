package com.pharmacy.admin_service.Controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(HttpSession session) {
        // Check if user is already logged in
        Long userId = (Long) session.getAttribute("userId");
        if (userId != null) {
            return "redirect:/dashboard";
        }
        return "login";
    }

    @GetMapping("/home")
    public String redirectToDeliveries() {
        return "redirect:/deliveries";
    }
}
