package com.pharmacy.admin_service.Controller;

import com.pharmacy.admin_service.entity.Prescription;
import com.pharmacy.admin_service.entity.Order;
import com.pharmacy.admin_service.service.PrescriptionService;
import com.pharmacy.admin_service.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/current-orders")
public class CurrentOrdersController {

    @Autowired
    private PrescriptionService prescriptionService;

    @Autowired
    private OrderService orderService;

    @GetMapping
    public String currentOrdersPage(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/";
        }

        List<Prescription> prescriptions = prescriptionService.getPrescriptionsByUserId(userId);
        List<Order> orders = orderService.getOrdersByUserId(userId);
        
        model.addAttribute("prescriptions", prescriptions);
        model.addAttribute("orders", orders);
        return "current-orders";
    }

    @GetMapping("/api")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getOrdersApi(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        Long userId = (Long) session.getAttribute("userId");
        
        if (userId == null) {
            response.put("success", false);
            response.put("message", "User not logged in");
            return ResponseEntity.ok(response);
        }

        try {
            List<Prescription> prescriptions = prescriptionService.getPrescriptionsByUserId(userId);
            List<Order> orders = orderService.getOrdersByUserId(userId);
            
            System.out.println("=== CURRENT ORDERS API ===");
            System.out.println("User ID: " + userId);
            System.out.println("Found " + prescriptions.size() + " prescriptions");
            System.out.println("Found " + orders.size() + " orders");
            
            for (Order order : orders) {
                System.out.println("Order: " + order.getOrderId() + " - Status: " + order.getStatus() + " - Amount: " + order.getTotalAmount() + " - Date: " + order.getOrderDate());
            }
            
            // Debug: Check if orders are being retrieved correctly
            System.out.println("=== DEBUG: Order Details ===");
            for (int i = 0; i < orders.size(); i++) {
                Order order = orders.get(i);
                System.out.println("Order " + i + ": ID=" + order.getId() + ", OrderID=" + order.getOrderId() + ", UserID=" + order.getUserId() + ", Status=" + order.getStatus());
            }
            
            response.put("success", true);
            response.put("prescriptions", prescriptions);
            response.put("orders", orders);
        } catch (Exception e) {
            System.out.println("ERROR loading orders: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Error loading orders: " + e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/prescription/{id}")
    @ResponseBody
    public Prescription getPrescriptionDetails(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return null;
        }

        return prescriptionService.getPrescriptionById(id)
                .filter(prescription -> prescription.getUser().getId().equals(userId))
                .orElse(null);
    }

    @DeleteMapping("/prescription/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> deletePrescription(@PathVariable Long id, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        Long userId = (Long) session.getAttribute("userId");
        
        if (userId == null) {
            response.put("success", false);
            response.put("message", "User not logged in");
            return ResponseEntity.ok(response);
        }

        try {
            // First verify the prescription belongs to the user
            Optional<Prescription> prescriptionOpt = prescriptionService.getPrescriptionById(id);
            if (!prescriptionOpt.isPresent()) {
                response.put("success", false);
                response.put("message", "Prescription not found");
                return ResponseEntity.ok(response);
            }
            
            Prescription prescription = prescriptionOpt.get();
            if (!prescription.getUser().getId().equals(userId)) {
                response.put("success", false);
                response.put("message", "Access denied - prescription does not belong to user");
                return ResponseEntity.ok(response);
            }
            
            // Now delete the prescription
            boolean deleted = prescriptionService.deletePrescription(id);
            if (deleted) {
                response.put("success", true);
                response.put("message", "Prescription deleted successfully");
            } else {
                response.put("success", false);
                response.put("message", "Failed to delete prescription");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error deleting prescription: " + e.getMessage());
        }

        return ResponseEntity.ok(response);
    }
}
