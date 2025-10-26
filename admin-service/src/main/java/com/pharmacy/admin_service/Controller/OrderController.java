package com.pharmacy.admin_service.Controller;

import com.pharmacy.admin_service.entity.Order;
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

@Controller
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping
    public String ordersPage(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/";
        }

        List<Order> orders = orderService.getOrdersByUserId(userId);
        model.addAttribute("orders", orders);
        return "orders";
    }

    @PostMapping("/create")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> createOrder(@RequestBody Map<String, Object> orderData, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            response.put("success", false);
            response.put("message", "User not logged in");
            return ResponseEntity.ok(response);
        }

        try {
            String shippingAddress = (String) orderData.get("shippingAddress");
            String paymentMethod = (String) orderData.get("paymentMethod");
            String notes = (String) orderData.get("notes");

            Order order = orderService.createOrderFromCart(userId, shippingAddress, paymentMethod, notes);
            
            response.put("success", true);
            response.put("message", "Order created successfully");
            response.put("orderId", order.getOrderId());
            response.put("order", order);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error creating order: " + e.getMessage());
        }

        return ResponseEntity.ok(response);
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
            List<Order> orders = orderService.getOrdersByUserId(userId);
            response.put("success", true);
            response.put("orders", orders);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error loading orders: " + e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{orderId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getOrderDetails(@PathVariable String orderId, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            response.put("success", false);
            response.put("message", "User not logged in");
            return ResponseEntity.ok(response);
        }

        try {
            Order order = orderService.getOrderByOrderId(orderId);
            
            // Verify the order belongs to the user
            if (!order.getUserId().equals(userId)) {
                response.put("success", false);
                response.put("message", "Access denied");
                return ResponseEntity.ok(response);
            }
            
            response.put("success", true);
            response.put("order", order);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error loading order: " + e.getMessage());
        }

        return ResponseEntity.ok(response);
    }
}
