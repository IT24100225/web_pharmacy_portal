// CashPaymentStrategy.java
package com.pharmacy.admin_service.strategy;

import com.pharmacy.admin_service.entity.Payment;
import com.pharmacy.admin_service.Repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class CashPaymentStrategy implements PaymentStrategy {

    @Autowired
    private PaymentRepository paymentRepository;

    @Override
    public Payment pay(double amount, String cardHolderName, String cardNumber, String expiryDate) {
        Payment payment = new Payment();
        payment.setAmount(amount);
        payment.setPaymentMethod("CASH");
        payment.setStatus("COMPLETED");
        payment.setCreatedAt(LocalDateTime.now());
        payment.setTransactionId(UUID.randomUUID().toString());
        return paymentRepository.save(payment);
    }
}
