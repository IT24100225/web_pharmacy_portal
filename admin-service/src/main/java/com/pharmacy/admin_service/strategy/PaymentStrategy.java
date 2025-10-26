// PaymentStrategy.java
package com.pharmacy.admin_service.strategy;

import com.pharmacy.admin_service.entity.Payment;

public interface PaymentStrategy {
    Payment pay(double amount, String cardHolderName, String cardNumber, String expiryDate);
}
