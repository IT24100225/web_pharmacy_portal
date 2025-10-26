package com.pharmacy.admin_service.Controller;

import com.pharmacy.admin_service.entity.Payment;
import com.pharmacy.admin_service.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    /**
     * Display all payments to accountant
     */
    @GetMapping("/payments")
    public String showPayments(Model model) {
        model.addAttribute("payments", paymentService.getAllPayments());
        return "payment"; // payment.html
    }

    /**
     * Update a payment record
     */
    @PostMapping("/updateStatus/{id}")
    public String updatePaymentStatus(@PathVariable Long id,
                                      @RequestParam("status") String status,
                                      RedirectAttributes redirectAttributes) {
        try {
            paymentService.updateStatus(id, status);
            redirectAttributes.addFlashAttribute("successMessage", "Payment status updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error updating payment: " + e.getMessage());
        }
        return "redirect:/payments";
    }


    /**
     * Delete a payment record
     */
    @PostMapping("/delete/{id}")
    public String deletePayment(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            paymentService.deletePayment(id);
            redirectAttributes.addFlashAttribute("successMessage", "Payment deleted successfully!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Validation failed: " + e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting payment: " + e.getMessage());
        }
        return "redirect:/payments";
    }
}
