package com.pharmacy.admin_service.service;

import com.pharmacy.admin_service.entity.CartItem;
import com.pharmacy.admin_service.entity.Order;
import com.pharmacy.admin_service.entity.OrderItem;
import com.pharmacy.admin_service.entity.Medicine;
import com.pharmacy.admin_service.entity.User;
import com.pharmacy.admin_service.Repository.OrderRepository;
import com.pharmacy.admin_service.Repository.OrderItemRepository;
import com.pharmacy.admin_service.Repository.CartItemRepository;
import com.pharmacy.admin_service.Repository.MedicineRepository;
import com.pharmacy.admin_service.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderIdService orderIdService;

    @Transactional
    public Order createOrderFromCart(Long userId, String shippingAddress, String paymentMethod, String notes) {
        System.out.println("=== ORDER SERVICE: createOrderFromCart ===");
        System.out.println("User ID: " + userId);
        
        try {
            // Generate order ID and tracking number
            String orderId = orderIdService.generateNextOrderId();
            String trackingNumber = orderIdService.generateTrackingNumber();
            System.out.println("Generated order ID: " + orderId);
            System.out.println("Generated tracking number: " + trackingNumber);
            
            // Check if order ID already exists
            if (orderRepository.findByOrderId(orderId).isPresent()) {
                System.out.println("Order ID already exists, generating new one");
                orderId = orderIdService.generateNextOrderId();
                System.out.println("New order ID: " + orderId);
            }
            
            // Check if tracking number already exists
            if (orderRepository.findByTrackingNumber(trackingNumber).isPresent()) {
                System.out.println("Tracking number already exists, generating new one");
                trackingNumber = orderIdService.generateTrackingNumber();
                System.out.println("New tracking number: " + trackingNumber);
            }

            // Create a simple order
            Order order = Order.builder()
                    .orderId(orderId)
                    .trackingNumber(trackingNumber)
                    .userId(userId)
                    .status("PENDING")
                    .orderDate(LocalDateTime.now())
                    .shippingAddress(shippingAddress != null ? shippingAddress : "No address")
                    .paymentMethod(paymentMethod != null ? paymentMethod : "CASH")
                    .notes(notes != null ? notes : "")
                    .totalAmount(0.0)
                    .build();

            Order savedOrder = orderRepository.save(order);
            System.out.println("Order saved with ID: " + savedOrder.getOrderId() + " and tracking: " + savedOrder.getTrackingNumber());

            // Try to get user and cart items, but don't fail if they don't exist
            try {
                User user = userRepository.findById(userId).orElse(null);
                if (user != null) {
                    List<CartItem> cartItems = cartItemRepository.findByUserOrderByCreatedAtDesc(user);
                    System.out.println("Found " + cartItems.size() + " cart items for user: " + user.getFullName());
                    
                    // Calculate total amount
                    double totalAmount = 0.0;
                    for (CartItem cartItem : cartItems) {
                        Medicine medicine = cartItem.getMedicine();
                        if (medicine != null) {
                            double itemTotal = medicine.getPrice() * cartItem.getQuantity();
                            totalAmount += itemTotal;
                            
                            // Create order item
                            OrderItem orderItem = OrderItem.builder()
                                    .order(savedOrder)
                                    .medicineId(medicine.getMedicineID())
                                    .medicineName(medicine.getName())
                                    .medicineBrand(medicine.getBrand())
                                    .quantity(cartItem.getQuantity())
                                    .unitPrice(medicine.getPrice())
                                    .totalPrice(itemTotal)
                                    .build();

                            OrderItem savedOrderItem = orderItemRepository.save(orderItem);
                            System.out.println("Saved order item: " + savedOrderItem.getId() + " for medicine: " + medicine.getName());
                        }
                    }
                    
                    // Update order with total amount
                    savedOrder.setTotalAmount(totalAmount);
                    System.out.println("Order updated with total amount: " + savedOrder.getTotalAmount());
                    
                    // Clear cart
                    cartItemRepository.deleteByUser(user);
                    System.out.println("Cart cleared for user: " + user.getFullName());
                } else {
                    System.out.println("User not found for ID: " + userId);
                }
            } catch (Exception e) {
                System.out.println("Warning: Could not process cart items: " + e.getMessage());
                e.printStackTrace();
            }

            return savedOrder;
        } catch (Exception e) {
            System.out.println("ERROR in createOrderFromCart: " + e.getMessage());
            e.printStackTrace();
            // Create a minimal order as fallback
            String fallbackId = "ORD-FALLBACK-" + System.currentTimeMillis();
            String fallbackTracking = orderIdService.generateTrackingNumber();
            Order fallbackOrder = Order.builder()
                    .orderId(fallbackId)
                    .trackingNumber(fallbackTracking)
                    .userId(userId)
                    .status("PENDING")
                    .orderDate(LocalDateTime.now())
                    .shippingAddress("No address")
                    .paymentMethod("CASH")
                    .notes("Fallback order")
                    .totalAmount(0.0)
                    .build();
            return orderRepository.save(fallbackOrder);
        }
    }

    public List<Order> getOrdersByUserId(Long userId) {
        System.out.println("=== ORDER SERVICE: getOrdersByUserId ===");
        System.out.println("User ID: " + userId);
        
        try {
            List<Order> orders = orderRepository.findByUserIdOrderByOrderDateDesc(userId);
            System.out.println("Found " + orders.size() + " orders for user " + userId);
            
            for (Order order : orders) {
                System.out.println("Order: " + order.getOrderId() + " - Status: " + order.getStatus() + " - Amount: " + order.getTotalAmount() + " - Tracking: " + order.getTrackingNumber());
            }
            
            return orders;
        } catch (Exception e) {
            System.out.println("ERROR in getOrdersByUserId: " + e.getMessage());
            e.printStackTrace();
            return new java.util.ArrayList<>();
        }
    }

    public Order getOrderByOrderId(String orderId) {
        return orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));
    }

    public List<Order> getOrdersByStatus(String status) {
        return orderRepository.findByStatusOrderByOrderDateDesc(status);
    }

    public List<Order> getOrdersByUserIdAndStatus(Long userId, String status) {
        return orderRepository.findByUserIdAndStatusOrderByOrderDateDesc(userId, status);
    }

    @Transactional
    public Order updateOrderStatus(String orderId, String status) {
        Order order = getOrderByOrderId(orderId);
        order.setStatus(status);
        return orderRepository.save(order);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Transactional
    public void deleteOrder(String orderId) {
        Order order = getOrderByOrderId(orderId);
        orderRepository.delete(order);
    }

    public Order saveOrder(Order order) {
        return orderRepository.save(order);
    }

    public List<OrderItem> getOrderItemsByOrderId(String orderId) {
        Order order = getOrderByOrderId(orderId);
        return orderItemRepository.findByOrderId(order.getId());
    }

    public OrderItem getOrderItemById(Long itemId) {
        return orderItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Order item not found: " + itemId));
    }

    @Transactional
    public OrderItem updateOrderItem(Long itemId, Integer quantity, Double unitPrice) {
        OrderItem orderItem = orderItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Order item not found: " + itemId));
        
        orderItem.setQuantity(quantity);
        orderItem.setUnitPrice(unitPrice);
        orderItem.setTotalPrice(quantity * unitPrice);
        
        OrderItem savedItem = orderItemRepository.save(orderItem);
        
        // Update order total amount
        updateOrderTotalAmount(orderItem.getOrder().getOrderId());
        
        return savedItem;
    }

    @Transactional
    public void deleteOrderItem(Long itemId) {
        OrderItem orderItem = orderItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Order item not found: " + itemId));
        
        String orderId = orderItem.getOrder().getOrderId();
        orderItemRepository.delete(orderItem);
        
        // Update order total amount
        updateOrderTotalAmount(orderId);
    }

    private void updateOrderTotalAmount(String orderId) {
        Order order = getOrderByOrderId(orderId);
        List<OrderItem> orderItems = orderItemRepository.findByOrderId(order.getId());
        
        double totalAmount = orderItems.stream()
                .mapToDouble(OrderItem::getTotalPrice)
                .sum();
        
        order.setTotalAmount(totalAmount);
        orderRepository.save(order);
    }

    // Get orders by year and month
    public List<Order> getOrdersByYearAndMonth(int year, int month) {
        return orderRepository.findByYearAndMonth(year, month);
    }

    // Get orders by year
    public List<Order> getOrdersByYear(int year) {
        return orderRepository.findByYear(year);
    }

    // Get monthly sales data for accountant
    public Map<String, Object> getMonthlySalesData(int year) {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> monthlyData = new ArrayList<>();
        
        // Get monthly summary data
        List<Object[]> summaryData = orderRepository.getMonthlySalesSummary(year);
        
        double totalYearlySales = 0.0;
        int totalYearlyOrders = 0;
        int totalYearlyUnits = 0;
        
        for (Object[] row : summaryData) {
            int month = (Integer) row[1];
            Long totalOrders = (Long) row[2];
            Double totalAmount = (Double) row[3];
            Long totalUnits = (Long) row[4];
            
            if (totalAmount == null) totalAmount = 0.0;
            if (totalUnits == null) totalUnits = 0L;
            
            // Get detailed orders for this month
            List<Order> monthOrders = orderRepository.findByYearAndMonth(year, month);
            
            Map<String, Object> monthData = new HashMap<>();
            monthData.put("month", month);
            monthData.put("monthName", getMonthName(month));
            monthData.put("totalOrders", totalOrders);
            monthData.put("totalAmount", totalAmount);
            monthData.put("totalUnits", totalUnits);
            monthData.put("orders", monthOrders);
            
            monthlyData.add(monthData);
            
            totalYearlySales += totalAmount;
            totalYearlyOrders += totalOrders.intValue();
            totalYearlyUnits += totalUnits.intValue();
        }
        
        result.put("year", year);
        result.put("monthlyData", monthlyData);
        result.put("totalYearlySales", totalYearlySales);
        result.put("totalYearlyOrders", totalYearlyOrders);
        result.put("totalYearlyUnits", totalYearlyUnits);
        
        return result;
    }
    
    private String getMonthName(int month) {
        String[] monthNames = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        };
        return monthNames[month - 1];
    }

}
