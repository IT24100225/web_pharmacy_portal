package com.pharmacy.admin_service.Controller;

import com.pharmacy.admin_service.entity.Payment;
import com.pharmacy.admin_service.entity.Order;
import com.pharmacy.admin_service.service.CartService;
import com.pharmacy.admin_service.service.PaymentService;
import com.pharmacy.admin_service.service.NotificationService;
import com.pharmacy.admin_service.service.OrderService;
import com.pharmacy.admin_service.dto.CartItemDTO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    @Autowired
    private CartService cartService;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private OrderService orderService;

    // Show checkout page - show cart items for confirmation
    @GetMapping
    public String showCheckoutPage(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/";
        }

        try {
            System.out.println("=== CHECKOUT PAGE LOADED ===");
            System.out.println("User ID: " + userId);
            
            // Get cart items first
            List<CartItemDTO> cartItems = cartService.getCartItems(userId);
            System.out.println("Cart items count: " + cartItems.size());

            if (cartItems.isEmpty()) {
                System.out.println("Cart is empty, redirecting to cart");
                return "redirect:/cart";
            }

            // Calculate total amount
            double totalAmount = cartItems.stream()
                    .mapToDouble(CartItemDTO::getTotalPrice)
                    .sum();
            System.out.println("Total amount: " + totalAmount);

            // Pass cart items and total to confirmation page
            model.addAttribute("cartItems", cartItems);
            model.addAttribute("totalAmount", totalAmount);
            model.addAttribute("shipping", 5.99);
            model.addAttribute("tax", totalAmount * 0.08);
            model.addAttribute("finalTotal", totalAmount + 5.99 + (totalAmount * 0.08));

            System.out.println("Redirecting to confirmation page");
            return "checkout-confirmation"; // checkout-confirmation.html
        } catch (Exception e) {
            System.out.println("ERROR loading checkout page: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/cart?error=checkout_loading_failed";
        }
    }

    // Process the payment
    @PostMapping("/process")
    public String processPayment(@RequestParam double amount,
                                 @RequestParam String paymentMethod,
                                 @RequestParam(required = false, defaultValue = "") String shippingAddress,
                                 @RequestParam(required = false) String cardHolderName,
                                 @RequestParam(required = false) String cardNumber,
                                 @RequestParam(required = false) String expiryDate,
                                 @RequestParam(required = false) String cvv,
                                 @RequestParam(required = false) String notes,
                                 HttpSession session,
                                 Model model) {

        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/";
        }

        // Handle empty shipping address
        if (shippingAddress == null || shippingAddress.trim().isEmpty()) {
            shippingAddress = "No address provided";
        }
        
        // Create order first
        Order order = orderService.createOrderFromCart(userId, shippingAddress, paymentMethod, notes);

        // Save payment using PaymentService
        Payment payment = paymentService.savePayment(
                amount,
                paymentMethod,
                cardHolderName,
                cardNumber,
                expiryDate
        );

        // Pass attributes to success page
        model.addAttribute("transactionId", payment.getTransactionId());
        model.addAttribute("orderId", order.getOrderId());
        model.addAttribute("amount", amount);
        model.addAttribute("customerName", (cardHolderName != null && !cardHolderName.isBlank()) ? cardHolderName : "Customer");
        model.addAttribute("paymentMethod", paymentMethod.toUpperCase());

        return "payment-success";
    }

    // API endpoint for creating order
    @PostMapping("/create-order")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> createOrder(@RequestBody Map<String, Object> orderData, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            response.put("success", false);
            response.put("message", "User not logged in");
            return ResponseEntity.ok(response);
        }

        String shippingAddress = (String) orderData.get("shippingAddress");
        String paymentMethod = (String) orderData.get("paymentMethod");
        String notes = (String) orderData.get("notes");

        System.out.println("=== CHECKOUT CONTROLLER: createOrder ===");
        System.out.println("User ID: " + userId);
        System.out.println("Shipping Address: " + shippingAddress);
        System.out.println("Payment Method: " + paymentMethod);
        System.out.println("Notes: " + notes);

        // Handle null or empty shipping address
        if (shippingAddress == null || shippingAddress.trim().isEmpty()) {
            shippingAddress = "No address provided";
        }

        Order order = orderService.createOrderFromCart(userId, shippingAddress, paymentMethod, notes);
        
        System.out.println("Order created successfully with ID: " + order.getOrderId() + " and tracking: " + order.getTrackingNumber());
        
        // Verify the order was saved by retrieving it
        try {
            Order retrievedOrder = orderService.getOrderByOrderId(order.getOrderId());
            System.out.println("Order verification - Retrieved order: " + retrievedOrder.getOrderId() + " with total: " + retrievedOrder.getTotalAmount());
        } catch (Exception e) {
            System.out.println("ERROR: Could not retrieve created order: " + e.getMessage());
        }
        
        response.put("success", true);
        response.put("message", "Order created successfully");
        response.put("orderId", order.getOrderId());
        response.put("trackingNumber", order.getTrackingNumber());
        response.put("order", order);
        
        return ResponseEntity.ok(response);
    }

}
