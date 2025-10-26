package com.pharmacy.admin_service.Controller;

import com.pharmacy.admin_service.entity.Medicine;
import com.pharmacy.admin_service.service.MedicineService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/discover-medicine")
public class DiscoverMedicineController {

    @Autowired
    private MedicineService medicineService;

    @GetMapping
    public String discoverMedicinePage(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/";
        }

        List<Medicine> medicines = medicineService.getAllMedicines();
        List<String> brands = medicines.stream()
                .map(Medicine::getBrand)
                .distinct()
                .toList();
        
        model.addAttribute("medicines", medicines);
        model.addAttribute("brands", brands);
        return "discover-medicine";
    }

    @GetMapping("/search")
    @ResponseBody
    public List<Medicine> searchMedicines(@RequestParam String query) {
        // Simple search implementation - you can enhance this
        List<Medicine> allMedicines = medicineService.getAllMedicines();
        return allMedicines.stream()
                .filter(medicine -> 
                    medicine.getName().toLowerCase().contains(query.toLowerCase()) ||
                    medicine.getBrand().toLowerCase().contains(query.toLowerCase()))
                .toList();
    }

    @GetMapping("/medicine/{id}")
    @ResponseBody
    public Medicine getMedicineDetails(@PathVariable String id) {
        return medicineService.getAllMedicines().stream()
                .filter(medicine -> medicine.getMedicineID().equals(id))
                .findFirst()
                .orElse(null);
    }

    @GetMapping("/category/{category}")
    public String categoryMedicinePage(@PathVariable String category, HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/";
        }

        List<Medicine> allMedicines = medicineService.getAllMedicines();
        List<Medicine> categoryMedicines = allMedicines.stream()
                .filter(medicine -> medicine.getBrand().equalsIgnoreCase(category))
                .toList();

        model.addAttribute("medicines", categoryMedicines);
        model.addAttribute("category", category);
        return "category-medicine";
    }
}

