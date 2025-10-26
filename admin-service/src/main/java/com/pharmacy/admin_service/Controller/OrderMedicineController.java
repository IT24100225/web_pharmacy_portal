package com.pharmacy.admin_service.Controller;

import com.pharmacy.admin_service.entity.Prescription;
import com.pharmacy.admin_service.entity.User;
import com.pharmacy.admin_service.service.PrescriptionService;
import com.pharmacy.admin_service.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/order-medicine")
public class OrderMedicineController {

    @Autowired
    private PrescriptionService prescriptionService;

    @Autowired
    private UserService userService;

    @GetMapping
    public String orderMedicinePage(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/";
        }

        Optional<User> user = userService.getUserById(userId);
        if (user.isPresent()) {
            model.addAttribute("user", user.get());
        }

        List<Prescription> prescriptions = prescriptionService.getPrescriptionsByUserId(userId);
        model.addAttribute("prescriptions", prescriptions);
        return "order-medicine";
    }

    @PostMapping("/upload")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> uploadPrescription(
            @RequestParam("file") MultipartFile file,
            @RequestParam("doctorName") String doctorName,
            @RequestParam("clinicName") String clinicName,
            @RequestParam("notes") String notes,
            HttpSession session) {
        
        Map<String, Object> response = new HashMap<>();
        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            response.put("success", false);
            response.put("message", "User not logged in");
            return ResponseEntity.ok(response);
        }

        try {
            Optional<User> user = userService.getUserById(userId);
            if (!user.isPresent()) {
                response.put("success", false);
                response.put("message", "User not found");
                return ResponseEntity.ok(response);
            }

            if (file.isEmpty()) {
                response.put("success", false);
                response.put("message", "Please select a file to upload");
                return ResponseEntity.ok(response);
            }

            // Validate file type
            String contentType = file.getContentType();
            if (contentType == null || (!contentType.equals("image/jpeg") && 
                !contentType.equals("image/png") && 
                !contentType.equals("application/pdf"))) {
                response.put("success", false);
                response.put("message", "Only JPEG, PNG, and PDF files are allowed");
                return ResponseEntity.ok(response);
            }

            // Validate file size (max 5MB)
            if (file.getSize() > 5 * 1024 * 1024) {
                response.put("success", false);
                response.put("message", "File size must be less than 5MB");
                return ResponseEntity.ok(response);
            }

            Prescription prescription = Prescription.builder()
                    .user(user.get())
                    .fileName(file.getOriginalFilename())
                    .fileType(contentType)
                    .fileSize(file.getSize())
                    .fileData(file.getBytes())
                    .doctorName(doctorName)
                    .clinicName(clinicName)
                    .notes(notes)
                    .status("PENDING")
                    .build();

            Prescription savedPrescription = prescriptionService.savePrescription(prescription);

            response.put("success", true);
            response.put("message", "Prescription uploaded successfully");
            response.put("prescriptionId", savedPrescription.getId());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error uploading prescription: " + e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/prescriptions")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getUserPrescriptions(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            response.put("success", false);
            response.put("message", "User not logged in");
            return ResponseEntity.ok(response);
        }

        try {
            List<Prescription> prescriptions = prescriptionService.getPrescriptionsByUserId(userId);
            response.put("success", true);
            response.put("prescriptions", prescriptions);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error fetching prescriptions: " + e.getMessage());
        }

        return ResponseEntity.ok(response);
    }
}

