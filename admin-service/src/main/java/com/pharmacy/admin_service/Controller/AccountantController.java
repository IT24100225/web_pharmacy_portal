package com.pharmacy.admin_service.Controller;

import com.pharmacy.admin_service.entity.Order;
import com.pharmacy.admin_service.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin/accountant")
public class AccountantController {

    @Autowired
    private OrderService orderService;


    @GetMapping("/api/monthly-sales/{year}")
    @ResponseBody
    public Map<String, Object> getMonthlySalesApi(@PathVariable int year, HttpSession session) {
        // Check if user is admin
        Long userId = (Long) session.getAttribute("userId");
        String userRole = (String) session.getAttribute("userRole");
        
        if (userId == null || !"ADMIN".equals(userRole)) {
            return Map.of("error", "Unauthorized access");
        }

        return orderService.getMonthlySalesData(year);
    }


    // API endpoints for accountant dashboard
    @GetMapping("/api/today-revenue")
    @ResponseBody
    public Map<String, Object> getTodayRevenue(HttpSession session) {
        if (!isAdmin(session)) {
            return Map.of("error", "Unauthorized access");
        }
        
        // Get today's revenue
        List<Order> todayOrders = orderService.getOrdersByYearAndMonth(
            LocalDate.now().getYear(), 
            LocalDate.now().getMonthValue()
        );
        
        double todayRevenue = todayOrders.stream()
            .filter(order -> order.getOrderDate().toLocalDate().equals(LocalDate.now()))
            .mapToDouble(Order::getTotalAmount)
            .sum();
            
        return Map.of("revenue", todayRevenue);
    }

    @GetMapping("/api/monthly-revenue")
    @ResponseBody
    public Map<String, Object> getMonthlyRevenue(HttpSession session) {
        if (!isAdmin(session)) {
            return Map.of("error", "Unauthorized access");
        }
        
        List<Order> monthOrders = orderService.getOrdersByYearAndMonth(
            LocalDate.now().getYear(), 
            LocalDate.now().getMonthValue()
        );
        
        double monthlyRevenue = monthOrders.stream()
            .mapToDouble(Order::getTotalAmount)
            .sum();
            
        return Map.of("revenue", monthlyRevenue);
    }

    @GetMapping("/api/total-orders")
    @ResponseBody
    public Map<String, Object> getTotalOrders(HttpSession session) {
        if (!isAdmin(session)) {
            return Map.of("error", "Unauthorized access");
        }
        
        List<Order> allOrders = orderService.getAllOrders();
        return Map.of("count", allOrders.size());
    }

    @GetMapping("/api/units-sold")
    @ResponseBody
    public Map<String, Object> getUnitsSold(HttpSession session) {
        if (!isAdmin(session)) {
            return Map.of("error", "Unauthorized access");
        }
        
        List<Order> allOrders = orderService.getAllOrders();
        int totalUnits = allOrders.stream()
            .filter(order -> order.getOrderItems() != null)
            .mapToInt(order -> order.getOrderItems().stream()
                .mapToInt(item -> item.getQuantity())
                .sum())
            .sum();
            
        return Map.of("units", totalUnits);
    }

    @GetMapping("/api/high-value-orders")
    @ResponseBody
    public List<Order> getHighValueOrders(HttpSession session) {
        if (!isAdmin(session)) {
            return List.of();
        }
        
        List<Order> allOrders = orderService.getAllOrders();
        return allOrders.stream()
            .filter(order -> order.getTotalAmount() > 100) // Orders over $100
            .sorted((a, b) -> Double.compare(b.getTotalAmount(), a.getTotalAmount()))
            .limit(5)
            .collect(java.util.stream.Collectors.toList());
    }

    @GetMapping("/api/financial-summary")
    @ResponseBody
    public Map<String, Object> getFinancialSummary(HttpSession session) {
        if (!isAdmin(session)) {
            return Map.of("error", "Unauthorized access");
        }
        
        List<Order> allOrders = orderService.getAllOrders();
        
        double avgOrderValue = allOrders.isEmpty() ? 0.0 : 
            allOrders.stream().mapToDouble(Order::getTotalAmount).average().orElse(0.0);
            
        // Find top month (simplified - just current month for now)
        String topMonth = LocalDate.now().getMonth().toString();
        
        // Calculate revenue growth (simplified)
        double revenueGrowth = 5.2; // Placeholder
        
        // Calculate pending payments
        double pendingPayments = allOrders.stream()
            .filter(order -> "PENDING".equals(order.getStatus()))
            .mapToDouble(Order::getTotalAmount)
            .sum();
            
        return Map.of(
            "avgOrderValue", avgOrderValue,
            "topMonth", topMonth,
            "revenueGrowth", revenueGrowth,
            "pendingPayments", pendingPayments
        );
    }

    private boolean isAdmin(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        String userRole = (String) session.getAttribute("userRole");
        return userId != null && "ADMIN".equals(userRole);
    }
}
