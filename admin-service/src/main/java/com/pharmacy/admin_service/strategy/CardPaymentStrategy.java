// CardPaymentStrategy.java
package com.pharmacy.admin_service.strategy;

import com.pharmacy.admin_service.entity.Payment;
import com.pharmacy.admin_service.Repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class CardPaymentStrategy implements PaymentStrategy {

    @Autowired
    private PaymentRepository paymentRepository;

    @Override
    public Payment pay(double amount, String cardHolderName, String cardNumber, String expiryDate) {
        Payment payment = new Payment();
        payment.setAmount(amount);
        payment.setPaymentMethod("CARD");
        payment.setStatus("COMPLETED");
        payment.setCreatedAt(LocalDateTime.now());
        payment.setTransactionId(UUID.randomUUID().toString());
        payment.setCardHolderName(cardHolderName);
        payment.setExpiryDate(expiryDate);

        String maskedNumber = "**** **** **** " + cardNumber.substring(cardNumber.length() - 4);
        payment.setMaskedCardNumber(maskedNumber);

        return paymentRepository.save(payment);
    }
}
