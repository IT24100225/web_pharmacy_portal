package com.pharmacy.admin_service.Controller;

import com.pharmacy.admin_service.entity.Order;
import com.pharmacy.admin_service.entity.OrderItem;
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
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/admin/orders")
public class AdminOrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private DeliveryService deliveryService;

    @GetMapping
    public String getAllOrders(Model model) {
        List<Order> orders = orderService.getAllOrders();
        model.addAttribute("orders", orders);
        return "admin-orders";
    }

    @PostMapping("/update-status/{orderId}")
    public String updateOrderStatus(@PathVariable String orderId, 
                                   @RequestParam String status,
                                   @RequestParam(required = false) String trackingNumber,
                                   RedirectAttributes redirectAttributes) {
        try {
            Order updatedOrder = orderService.updateOrderStatus(orderId, status);
            
            // Update tracking number if provided
            if (trackingNumber != null && !trackingNumber.trim().isEmpty()) {
                updatedOrder.setTrackingNumber(trackingNumber);
                orderService.saveOrder(updatedOrder);
            }
            
            // Create or update delivery record for certain statuses
            if (status.equals("SHIPPED") || status.equals("OUT_FOR_DELIVERY") || status.equals("DELIVERED")) {
                createOrUpdateDelivery(updatedOrder, status);
            }
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Order " + orderId + " status updated to " + status + " successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Error updating order status: " + e.getMessage());
        }
        return "redirect:/admin/orders";
    }

    @GetMapping("/delete/{orderId}")
    public String deleteOrder(@PathVariable String orderId, 
                             RedirectAttributes redirectAttributes) {
        try {
            orderService.deleteOrder(orderId);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Order " + orderId + " deleted successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Error deleting order: " + e.getMessage());
        }
        return "redirect:/admin/orders";
    }

    @GetMapping("/view/{orderId}")
    public String viewOrder(@PathVariable String orderId, Model model) {
        try {
            Order order = orderService.getOrderByOrderId(orderId);
            model.addAttribute("order", order);
            
            // Get order items
            List<OrderItem> orderItems = orderService.getOrderItemsByOrderId(orderId);
            model.addAttribute("orderItems", orderItems);
            
            // Get delivery information if exists
            Optional<Delivery> delivery = deliveryService.getDeliveryByOrderId(orderId);
            if (delivery.isPresent()) {
                model.addAttribute("delivery", delivery.get());
            }
            
            return "admin-order-details";
        } catch (Exception e) {
            return "redirect:/admin/orders";
        }
    }

    @GetMapping("/delivery-management")
    public String deliveryManagement(Model model) {
        List<Order> orders = orderService.getAllOrders();
        List<Delivery> deliveries = deliveryService.getAllDeliveries();
        
        model.addAttribute("orders", orders);
        model.addAttribute("deliveries", deliveries);
        model.addAttribute("deliveryStatuses", DeliveryStatus.values());
        
        return "admin-delivery-management";
    }

    @PostMapping("/edit-item/{itemId}")
    public String editOrderItem(@PathVariable Long itemId, 
                               @RequestParam Integer quantity,
                               @RequestParam Double unitPrice,
                               RedirectAttributes redirectAttributes) {
        try {
            orderService.updateOrderItem(itemId, quantity, unitPrice);
            redirectAttributes.addFlashAttribute("successMessage", "Order item updated successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error updating order item: " + e.getMessage());
        }
        
        // Get the order ID to redirect back to the order details page
        try {
            OrderItem orderItem = orderService.getOrderItemById(itemId);
            return "redirect:/admin/orders/view/" + orderItem.getOrder().getOrderId();
        } catch (Exception e) {
            return "redirect:/admin/orders";
        }
    }

    @PostMapping("/delete-item/{itemId}")
    public String deleteOrderItem(@PathVariable Long itemId, RedirectAttributes redirectAttributes) {
        try {
            // Get order ID before deleting
            OrderItem orderItem = orderService.getOrderItemById(itemId);
            String orderId = orderItem.getOrder().getOrderId();
            
            orderService.deleteOrderItem(itemId);
            redirectAttributes.addFlashAttribute("successMessage", "Order item deleted successfully");
            
            return "redirect:/admin/orders/view/" + orderId;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting order item: " + e.getMessage());
            return "redirect:/admin/orders";
        }
    }

    @PostMapping("/create-delivery/{orderId}")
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
        return "redirect:/admin/orders/delivery-management";
    }

    @PostMapping("/update-delivery-status/{deliveryId}")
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
        return "redirect:/admin/orders/delivery-management";
    }

    private void createOrUpdateDelivery(Order order, String status) {
        try {
            Optional<Delivery> existingDelivery = deliveryService.getDeliveryByOrderId(order.getOrderId());
            
            if (existingDelivery.isPresent()) {
                // Update existing delivery
                Delivery delivery = existingDelivery.get();
                delivery.setDeliveryStatus(mapOrderStatusToDeliveryStatus(status));
                deliveryService.updateDelivery(delivery.getDeliveryId(), delivery);
            } else {
                // Create new delivery
                Delivery delivery = new Delivery();
                delivery.setOrderName("Order #" + order.getOrderId());
                delivery.setCustomerName("Customer #" + order.getUserId());
                delivery.setAddress(order.getShippingAddress());
                delivery.setPhoneNumber("N/A");
                delivery.setEmail("customer@example.com");
                delivery.setQuantity(1);
                delivery.setDeliveryDate(LocalDate.now().plusDays(1));
                delivery.setDeliveryStatus(mapOrderStatusToDeliveryStatus(status));
                
                deliveryService.createDelivery(delivery);
            }
        } catch (Exception e) {
            System.err.println("Error creating/updating delivery: " + e.getMessage());
        }
    }

    private DeliveryStatus mapOrderStatusToDeliveryStatus(String orderStatus) {
        switch (orderStatus) {
            case "SHIPPED":
                return DeliveryStatus.IN_TRANSIT;
            case "OUT_FOR_DELIVERY":
                return DeliveryStatus.OUT_FOR_DELIVERY;
            case "DELIVERED":
                return DeliveryStatus.DELIVERED;
            case "CANCELLED":
                return DeliveryStatus.CANCELLED;
            default:
                return DeliveryStatus.PENDING;
        }
    }
}
