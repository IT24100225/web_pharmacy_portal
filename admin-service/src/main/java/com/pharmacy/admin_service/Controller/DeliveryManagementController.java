package com.pharmacy.admin_service.Controller;

import com.pharmacy.admin_service.entity.Order;
import com.pharmacy.admin_service.model.Delivery;
import com.pharmacy.admin_service.model.DeliveryStatus;
import com.pharmacy.admin_service.service.OrderService;
import com.pharmacy.admin_service.service.DeliveryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.ResponseEntity;

@Controller
@RequestMapping("/admin/delivery")
public class DeliveryManagementController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private DeliveryService deliveryService;

    @GetMapping("/management")
    public String deliveryManagement(Model model) {
        try {
            List<Order> orders = orderService.getAllOrders();
            List<Delivery> deliveries = deliveryService.getAllDeliveries();
            
            model.addAttribute("orders", orders);
            model.addAttribute("deliveries", deliveries);
            model.addAttribute("deliveryStatuses", DeliveryStatus.values());
            
            return "admin-delivery-management";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Error loading delivery management: " + e.getMessage());
            return "admin-delivery-management";
        }
    }

    @PostMapping("/create/{orderId}")
    public String createDelivery(@PathVariable String orderId,
                                @RequestParam String customerName,
                                @RequestParam String address,
                                @RequestParam String phoneNumber,
                                @RequestParam String email,
                                @RequestParam Integer quantity,
                                @RequestParam String deliveryDate,
                                RedirectAttributes redirectAttributes) {
        try {
            Order order = orderService.getOrderByOrderId(orderId);
            
            Delivery delivery = new Delivery();
            delivery.setOrderName("Order #" + orderId);
            delivery.setCustomerName(customerName);
            delivery.setAddress(address);
            delivery.setPhoneNumber(phoneNumber);
            delivery.setEmail(email);
            delivery.setQuantity(quantity);
            delivery.setDeliveryDate(LocalDate.parse(deliveryDate));
            delivery.setDeliveryStatus(DeliveryStatus.PENDING);
            
            deliveryService.createDelivery(delivery);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Delivery created successfully for Order #" + orderId);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Error creating delivery: " + e.getMessage());
        }
        return "redirect:/admin/delivery/management";
    }

    @PostMapping("/update-status/{deliveryId}")
    public String updateDeliveryStatus(@PathVariable Long deliveryId,
                                      @RequestParam DeliveryStatus status,
                                      RedirectAttributes redirectAttributes) {
        try {
            Optional<Delivery> deliveryOpt = deliveryService.getDeliveryById(deliveryId);
            if (deliveryOpt.isPresent()) {
                Delivery delivery = deliveryOpt.get();
                delivery.setDeliveryStatus(status);
                deliveryService.updateDelivery(deliveryId, delivery);
                
                redirectAttributes.addFlashAttribute("successMessage", 
                    "Delivery status updated to " + status + " successfully");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", 
                    "Delivery not found");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Error updating delivery status: " + e.getMessage());
        }
        return "redirect:/admin/delivery/management";
    }

    @GetMapping("/delete/{deliveryId}")
    public String deleteDelivery(@PathVariable Long deliveryId,
                                RedirectAttributes redirectAttributes) {
        try {
            deliveryService.deleteDelivery(deliveryId);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Delivery deleted successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Error deleting delivery: " + e.getMessage());
        }
        return "redirect:/admin/delivery/management";
    }

    @GetMapping("/api/deliveries")
    @ResponseBody
    public List<Delivery> getAllDeliveriesApi() {
        return deliveryService.getAllDeliveries();
    }

    @GetMapping("/api/orders")
    @ResponseBody
    public List<Order> getAllOrdersApi() {
        return orderService.getAllOrders();
    }

    @GetMapping("/test")
    public String testPage() {
        return "test-delivery";
    }

    @GetMapping("/api/test-orders")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> testOrdersApi() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Order> orders = orderService.getAllOrders();
            response.put("success", true);
            response.put("count", orders.size());
            response.put("orders", orders);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.ok(response);
        }
    }

}
