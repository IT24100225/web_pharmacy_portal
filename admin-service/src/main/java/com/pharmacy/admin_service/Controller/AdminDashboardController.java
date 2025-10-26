package com.pharmacy.admin_service.Controller;

import com.pharmacy.admin_service.entity.CartItem;
import com.pharmacy.admin_service.entity.Payment;
import com.pharmacy.admin_service.entity.User;
import com.pharmacy.admin_service.Repository.CartItemRepository;
import com.pharmacy.admin_service.Repository.PaymentRepository;
import com.pharmacy.admin_service.Repository.UserRepository;
import com.pharmacy.admin_service.service.MedicineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
public class AdminDashboardController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private MedicineService medicineService;

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // Total customers
        long totalCustomers = userRepository.count();
        stats.put("totalCustomers", totalCustomers);
        
        // Active orders (payments with PENDING status)
        long activeOrders = paymentRepository.countByStatus("PENDING");
        stats.put("activeOrders", activeOrders);
        
        // Total revenue (sum of all successful payments)
        Double totalRevenue = paymentRepository.findAll().stream()
                .filter(payment -> "COMPLETED".equals(payment.getStatus()) || "SUCCESS".equals(payment.getStatus()))
                .mapToDouble(Payment::getAmount)
                .sum();
        stats.put("totalRevenue", totalRevenue);
        
        // Medicine stock (total quantity of all medicines)
        long medicineStock = medicineService.getAllMedicines().stream()
                .mapToLong(medicine -> medicine.getQuantity())
                .sum();
        stats.put("medicineStock", medicineStock);
        
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/recent-orders")
    public ResponseEntity<List<Map<String, Object>>> getRecentOrders() {
        List<Payment> recentPayments = paymentRepository.findAll().stream()
                .sorted((p1, p2) -> p2.getCreatedAt().compareTo(p1.getCreatedAt()))
                .limit(10)
                .collect(Collectors.toList());
        
        List<Map<String, Object>> orders = recentPayments.stream()
                .map(payment -> {
                    Map<String, Object> order = new HashMap<>();
                    order.put("id", payment.getId());
                    order.put("amount", payment.getAmount());
                    order.put("status", payment.getStatus());
                    order.put("customerName", payment.getCardHolderName() != null ? 
                            payment.getCardHolderName() : "Customer");
                    order.put("timestamp", payment.getCreatedAt().format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")));
                    return order;
                })
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/customer-activities")
    public ResponseEntity<List<Map<String, Object>>> getCustomerActivities() {
        List<Map<String, Object>> activities = new ArrayList<>();
        
        // Get recent cart activities
        List<CartItem> recentCartItems = cartItemRepository.findAll().stream()
                .sorted((c1, c2) -> c2.getCreatedAt().compareTo(c1.getCreatedAt()))
                .limit(5)
                .collect(Collectors.toList());
        
        for (CartItem cartItem : recentCartItems) {
            Map<String, Object> activity = new HashMap<>();
            activity.put("action", "Added " + cartItem.getQuantity() + " " + cartItem.getMedicine().getBrand() + " to cart");
            activity.put("customerName", cartItem.getUser().getFullName());
            activity.put("timestamp", cartItem.getCreatedAt().format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")));
            activities.add(activity);
        }
        
        // Get recent payments
        List<Payment> recentPayments = paymentRepository.findAll().stream()
                .sorted((p1, p2) -> p2.getCreatedAt().compareTo(p1.getCreatedAt()))
                .limit(5)
                .collect(Collectors.toList());
        
        for (Payment payment : recentPayments) {
            Map<String, Object> activity = new HashMap<>();
            activity.put("action", "Made payment of $" + payment.getAmount() + " (" + payment.getStatus() + ")");
            activity.put("customerName", payment.getCardHolderName() != null ? 
                    payment.getCardHolderName() : "Customer");
            activity.put("timestamp", payment.getCreatedAt().format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")));
            activities.add(activity);
        }
        
        // Sort all activities by timestamp
        activities.sort((a1, a2) -> ((String) a2.get("timestamp")).compareTo((String) a1.get("timestamp")));
        
        return ResponseEntity.ok(activities.stream().limit(10).collect(Collectors.toList()));
    }
}

