package com.pharmacy.admin_service.service;

import com.pharmacy.admin_service.Repository.OrderRepository;
import com.pharmacy.admin_service.util.OrderIdGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class OrderIdService {

    @Autowired
    private OrderRepository orderRepository;

    public String generateNextOrderId() {
        try {
            String orderId = OrderIdGenerator.generateOrderId();
            System.out.println("Generated order ID: " + orderId);
            return orderId;
        } catch (Exception e) {
            System.out.println("Error generating order ID: " + e.getMessage());
            // Fallback to timestamp-based ID if there's any issue
            String fallbackId = "ORD-" + System.currentTimeMillis();
            System.out.println("Using fallback order ID: " + fallbackId);
            return fallbackId;
        }
    }
    
    public String generateTrackingNumber() {
        try {
            String trackingNumber = OrderIdGenerator.generateTrackingNumber();
            System.out.println("Generated tracking number: " + trackingNumber);
            return trackingNumber;
        } catch (Exception e) {
            System.out.println("Error generating tracking number: " + e.getMessage());
            // Fallback to timestamp-based tracking number
            String fallbackTracking = String.valueOf(System.currentTimeMillis()).substring(3); // Last 10 digits
            System.out.println("Using fallback tracking number: " + fallbackTracking);
            return fallbackTracking;
        }
    }
}
