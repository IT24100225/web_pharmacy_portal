// PaymentContext.java
package com.pharmacy.admin_service.strategy;

import com.pharmacy.admin_service.entity.Payment;
import org.springframework.stereotype.Component;

@Component
public class PaymentContext {

    private PaymentStrategy paymentStrategy;

    public void setPaymentStrategy(PaymentStrategy paymentStrategy) {
        this.paymentStrategy = paymentStrategy;
    }

    public Payment executePayment(double amount, String cardHolderName, String cardNumber, String expiryDate) {
        return paymentStrategy.pay(amount, cardHolderName, cardNumber, expiryDate);
    }
}
