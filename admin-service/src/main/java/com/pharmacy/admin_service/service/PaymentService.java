package com.pharmacy.admin_service.service;

import com.pharmacy.admin_service.dto.FinancialReportDTO;
import com.pharmacy.admin_service.entity.Payment;
import com.pharmacy.admin_service.Repository.PaymentRepository;
import com.pharmacy.admin_service.strategy.CardPaymentStrategy;
import com.pharmacy.admin_service.strategy.CashPaymentStrategy;
import com.pharmacy.admin_service.strategy.PaymentContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.*;
import java.util.*;

@Service
public class PaymentService {

    @Autowired
    private PaymentContext paymentContext;

    @Autowired
    private CardPaymentStrategy cardPaymentStrategy;
    @Autowired
    private CashPaymentStrategy cashPaymentStrategy;


    @Autowired
    private PaymentRepository paymentRepository;

    private static final Set<String> VALID_STATUSES = Set.of("SUCCESS", "FAILED", "PENDING", "COMPLETED");

    /**
     * Automatically save a payment during checkout.
     */
    public Payment savePayment(double amount,
                               String paymentMethod,
                               String cardHolderName,
                               String cardNumber,
                               String expiryDate) {

        if ("CASH".equalsIgnoreCase(paymentMethod)) {
            paymentContext.setPaymentStrategy(cashPaymentStrategy);
        } else {
            paymentContext.setPaymentStrategy(cardPaymentStrategy);
        }


        // Execute payment using the chosen strategy
        return paymentContext.executePayment(amount, cardHolderName, cardNumber, expiryDate);
    }


    /**
     * Update an existing payment safely by fetching from DB first.
     */
    public void updateStatus(Long id, String status) {
        Payment existingPayment = paymentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Payment with ID " + id + " not found."));

        existingPayment.setStatus(status);
        paymentRepository.save(existingPayment);
    }



    /**
     * Get all payments.
     */
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    /**
     * Get payment by ID.
     */
    public Optional<Payment> getPaymentById(Long id) {
        return paymentRepository.findById(id);
    }

    /**
     * Delete payment with validation.
     */
    public void deletePayment(Long id) {
        Optional<Payment> existingPayment = paymentRepository.findById(id);
        if (existingPayment.isEmpty()) {
            throw new IllegalArgumentException("Cannot delete: Payment with ID " + id + " does not exist.");
        }
        paymentRepository.deleteById(id);
    }

    /**
     * Generate financial report for a given period type.
     */
    public FinancialReportDTO generateReport(String periodType) {
        if (periodType == null || periodType.isBlank()) {
            throw new IllegalArgumentException("Period type cannot be null or empty.");
        }

        LocalDateTime startDate;
        LocalDateTime endDate = LocalDateTime.now();
        LocalDate today = LocalDate.now();

        switch (periodType.toLowerCase()) {
            case "today" -> startDate = today.atStartOfDay();
            case "thisweek" -> startDate = today.with(DayOfWeek.MONDAY).atStartOfDay();
            case "thismonth" -> startDate = YearMonth.from(today).atDay(1).atStartOfDay();
            case "thisquarter" -> {
                int quarter = (today.getMonthValue() - 1) / 3 + 1;
                startDate = LocalDate.of(today.getYear(), (quarter - 1) * 3 + 1, 1).atStartOfDay();
            }
            case "thisyear" -> startDate = LocalDate.of(today.getYear(), 1, 1).atStartOfDay();
            case "customrange" -> throw new IllegalArgumentException("Custom range requires startDate and endDate parameters.");
            default -> throw new IllegalArgumentException(
                    "Invalid period type: must be 'today', 'thisweek', 'thismonth', 'thisquarter', 'thisyear', or 'customrange'."
            );
        }

        if (!"customrange".equalsIgnoreCase(periodType)) {
            endDate = endDate.withHour(23).withMinute(59).withSecond(59).withNano(999999999);
        }

        List<Payment> payments = paymentRepository.findByDateRange(startDate, endDate);

        FinancialReportDTO report = new FinancialReportDTO();
        report.setPeriod(
                periodType.substring(0, 1).toUpperCase() +
                        periodType.substring(1).toLowerCase().replace("this", "") +
                        " " + today.getYear()
        );

        double totalAmount = 0.0;
        long totalTransactions = payments.size();
        long successful = 0, failed = 0, pending = 0;

        for (Payment p : payments) {
            totalAmount += p.getAmount();
            switch (p.getStatus().toUpperCase()) {
                case "SUCCESS" -> successful++;
                case "FAILED" -> failed++;
                case "PENDING" -> pending++;
            }
        }

        report.setTotalAmount(totalAmount);
        report.setTotalTransactions(totalTransactions);
        report.setSuccessfulTransactions(successful);
        report.setFailedTransactions(failed);
        report.setPendingTransactions(pending);

        return report;
    }

    /**
     * Validate the payment data before saving or updating.
     * @param isUpdate true if validating for update operation
     */
    private void validatePaymentData(Payment payment, boolean isUpdate) {
        if (payment == null) {
            throw new IllegalArgumentException("Payment object cannot be null.");
        }

        if (payment.getAmount() <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero.");
        }

        if (payment.getStatus() == null || !VALID_STATUSES.contains(payment.getStatus().toUpperCase())) {
            throw new IllegalArgumentException("Invalid payment status. Allowed values: SUCCESS, FAILED, PENDING, COMPLETED.");
        }

        if (isUpdate && payment.getCreatedAt() == null) {
            throw new IllegalArgumentException("Payment date (createdAt) cannot be null for update.");
        }

        if (!isUpdate && payment.getId() != null) {
            throw new IllegalArgumentException("Payment ID should not be provided when creating a new payment.");
        }
    }
}
