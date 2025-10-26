package com.pharmacy.admin_service.Controller;

import com.pharmacy.admin_service.entity.CartItem;
import com.pharmacy.admin_service.service.CartService;
import com.pharmacy.admin_service.service.NotificationService;
import com.pharmacy.admin_service.service.UserService;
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
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserService userService;

    @GetMapping
    public String cartPage(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/";
        }

        List<CartItem> cartItems = cartService.getCartItemsByUserId(userId);
        model.addAttribute("cartItems", cartItems);
        return "cart";
    }

    @PostMapping("/add")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> addToCart(@RequestBody Map<String, Object> cartData, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            response.put("success", false);
            response.put("message", "User not logged in");
            return ResponseEntity.ok(response);
        }

        try {
            String medicineId = (String) cartData.get("medicineId");
            Integer quantity = (Integer) cartData.get("quantity");

            if (medicineId == null || quantity == null || quantity <= 0) {
                response.put("success", false);
                response.put("message", "Invalid cart data");
                return ResponseEntity.ok(response);
            }

            CartItem cartItem = cartService.addToCart(userId, medicineId, quantity);
            
            // Notify admin dashboard
            userService.getUserById(userId).ifPresent(user -> {
                notificationService.notifyCustomerActivity(
                    user.getFullName(),
                    "Added item to cart",
                    "Added " + quantity + " units of medicine " + medicineId
                );
            });
            
            response.put("success", true);
            response.put("message", "Item added to cart");
            response.put("cartItem", cartItem);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error adding to cart: " + e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    @PostMapping("/update/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateCartItem(@PathVariable Long id, @RequestBody Map<String, Integer> data, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            response.put("success", false);
            response.put("message", "User not logged in");
            return ResponseEntity.ok(response);
        }

        try {
            Integer quantity = data.get("quantity");
            if (quantity == null || quantity <= 0) {
                response.put("success", false);
                response.put("message", "Invalid quantity");
                return ResponseEntity.ok(response);
            }

            CartItem updatedItem = cartService.updateCartItemQuantity(id, quantity, userId);
            response.put("success", true);
            response.put("message", "Cart item updated");
            response.put("cartItem", updatedItem);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error updating cart item: " + e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/remove/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> removeFromCart(@PathVariable Long id, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            response.put("success", false);
            response.put("message", "User not logged in");
            return ResponseEntity.ok(response);
        }

        try {
            boolean removed = cartService.removeFromCart(id, userId);
            if (removed) {
                response.put("success", true);
                response.put("message", "Item removed from cart");
            } else {
                response.put("success", false);
                response.put("message", "Item not found in cart");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error removing from cart: " + e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/api")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getCartItemsApi(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            response.put("success", false);
            response.put("message", "User not logged in");
            response.put("cartItems", new java.util.ArrayList<>());
            return ResponseEntity.ok(response);
        }

        try {
            List<CartItem> cartItems = cartService.getCartItemsByUserId(userId);
            response.put("success", true);
            response.put("cartItems", cartItems);
            response.put("count", cartItems.size());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error loading cart items: " + e.getMessage());
            response.put("cartItems", new java.util.ArrayList<>());
            response.put("count", 0);
        }
        return ResponseEntity.ok(response);
    }

    @GetMapping("/count")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getCartCount(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            response.put("success", false);
            response.put("count", 0);
            return ResponseEntity.ok(response);
        }

        try {
            int count = cartService.getCartItemCount(userId);
            response.put("success", true);
            response.put("count", count);
        } catch (Exception e) {
            response.put("success", false);
            response.put("count", 0);
        }

        return ResponseEntity.ok(response);
    }
}
