package com.pharmacy.admin_service.service;

import com.pharmacy.admin_service.model.Delivery;
import com.pharmacy.admin_service.model.DeliveryStatus;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    
    public void sendNewDeliveryEmail(Delivery delivery) {
        // Simulate email sending
        System.out.println("Sending new delivery confirmation email to: " + delivery.getEmail());
        System.out.println("Delivery ID: " + delivery.getDeliveryId());
        System.out.println("Order: " + delivery.getOrderName());
        System.out.println("Status: " + delivery.getDeliveryStatus());
    }
    
    public void sendStatusUpdateEmail(Delivery delivery, DeliveryStatus oldStatus, DeliveryStatus newStatus) {
        // Simulate email sending
        System.out.println("Sending status update email to: " + delivery.getEmail());
        System.out.println("Delivery ID: " + delivery.getDeliveryId());
        System.out.println("Status changed from: " + oldStatus + " to: " + newStatus);
    }
    
    public void sendDeliveryCancellationEmail(Delivery delivery) {
        // Simulate email sending
        System.out.println("Sending delivery cancellation email to: " + delivery.getEmail());
        System.out.println("Delivery ID: " + delivery.getDeliveryId());
        System.out.println("Order: " + delivery.getOrderName());
    }
}