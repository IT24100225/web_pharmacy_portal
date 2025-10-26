package com.pharmacy.admin_service.service;

import com.pharmacy.admin_service.entity.MonthlyRevenue;
import com.pharmacy.admin_service.entity.Payment;
import com.pharmacy.admin_service.Repository.MonthlyRevenueRepository;
import com.pharmacy.admin_service.Repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Service
public class MonthlyRevenueService {

    @Autowired
    private MonthlyRevenueRepository monthlyRevenueRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    public List<MonthlyRevenue> getAllMonthlyRevenues() {
        return monthlyRevenueRepository.findAllOrderByYearMonthDesc();
    }

    public Optional<MonthlyRevenue> getMonthlyRevenueById(Long id) {
        return monthlyRevenueRepository.findById(id);
    }

    public Optional<MonthlyRevenue> getMonthlyRevenueByYearMonth(YearMonth yearMonth) {
        return monthlyRevenueRepository.findByYearMonth(yearMonth);
    }

    public MonthlyRevenue createOrUpdateMonthlyRevenue(YearMonth yearMonth) {
        // Calculate revenue data for the month
        LocalDateTime startOfMonth = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime endOfMonth = yearMonth.atEndOfMonth().atTime(23, 59, 59);

        List<Payment> payments = paymentRepository.findByDateRange(startOfMonth, endOfMonth);
        
        double totalRevenue = payments.stream()
                .filter(p -> "COMPLETED".equals(p.getStatus()) || "SUCCESS".equals(p.getStatus()))
                .mapToDouble(Payment::getAmount)
                .sum();

        long totalOrders = payments.size();
        long successfulOrders = payments.stream()
                .mapToLong(p -> ("COMPLETED".equals(p.getStatus()) || "SUCCESS".equals(p.getStatus())) ? 1 : 0)
                .sum();
        long failedOrders = payments.stream()
                .mapToLong(p -> "FAILED".equals(p.getStatus()) ? 1 : 0)
                .sum();

        // Check if record exists
        Optional<MonthlyRevenue> existing = monthlyRevenueRepository.findByYearMonth(yearMonth);
        
        if (existing.isPresent()) {
            MonthlyRevenue revenue = existing.get();
            revenue.setTotalRevenue(totalRevenue);
            revenue.setTotalOrders(totalOrders);
            revenue.setSuccessfulOrders(successfulOrders);
            revenue.setFailedOrders(failedOrders);
            return monthlyRevenueRepository.save(revenue);
        } else {
            MonthlyRevenue newRevenue = MonthlyRevenue.builder()
                    .yearMonth(yearMonth)
                    .totalRevenue(totalRevenue)
                    .totalOrders(totalOrders)
                    .successfulOrders(successfulOrders)
                    .failedOrders(failedOrders)
                    .build();
            return monthlyRevenueRepository.save(newRevenue);
        }
    }

    public MonthlyRevenue updateMonthlyRevenue(Long id, MonthlyRevenue updatedRevenue) {
        MonthlyRevenue existing = monthlyRevenueRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Monthly revenue not found with id: " + id));
        
        existing.setTotalRevenue(updatedRevenue.getTotalRevenue());
        existing.setTotalOrders(updatedRevenue.getTotalOrders());
        existing.setSuccessfulOrders(updatedRevenue.getSuccessfulOrders());
        existing.setFailedOrders(updatedRevenue.getFailedOrders());
        existing.setNotes(updatedRevenue.getNotes());
        
        return monthlyRevenueRepository.save(existing);
    }

    public void deleteMonthlyRevenue(Long id) {
        if (!monthlyRevenueRepository.existsById(id)) {
            throw new RuntimeException("Monthly revenue not found with id: " + id);
        }
        monthlyRevenueRepository.deleteById(id);
    }

    public MonthlyRevenue addNotes(Long id, String notes) {
        MonthlyRevenue revenue = monthlyRevenueRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Monthly revenue not found with id: " + id));
        revenue.setNotes(notes);
        return monthlyRevenueRepository.save(revenue);
    }
}
