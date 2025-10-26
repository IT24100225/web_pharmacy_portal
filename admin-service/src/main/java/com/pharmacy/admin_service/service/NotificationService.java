package com.pharmacy.admin_service.service;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
public class NotificationService {

    public void notifyCustomerActivity(String customerName, String activity, String details) {
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "customer_activity");
        notification.put("customerName", customerName);
        notification.put("activity", activity);
        notification.put("details", details);
        notification.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")));
        
        // Log notification instead of sending via WebSocket
        System.out.println("Customer Activity Notification: " + notification);
    }

    public void notifyOrderUpdate(String orderId, String status, String customerName) {
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "order_update");
        notification.put("orderId", orderId);
        notification.put("status", status);
        notification.put("customerName", customerName);
        notification.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")));
        
        // Log notification instead of sending via WebSocket
        System.out.println("Order Update Notification: " + notification);
    }

    public void notifyPaymentUpdate(String transactionId, String status, Double amount) {
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "payment_update");
        notification.put("transactionId", transactionId);
        notification.put("status", status);
        notification.put("amount", amount);
        notification.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")));
        
        // Log notification instead of sending via WebSocket
        System.out.println("Payment Update Notification: " + notification);
    }
}