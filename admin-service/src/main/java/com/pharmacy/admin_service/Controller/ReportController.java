package com.pharmacy.admin_service.Controller;

import com.pharmacy.admin_service.dto.FinancialReportDTO;
import com.pharmacy.admin_service.entity.MonthlyRevenue;
import com.pharmacy.admin_service.service.MonthlyRevenueService;
import com.pharmacy.admin_service.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Controller
public class ReportController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private MonthlyRevenueService monthlyRevenueService;

    // Endpoint to open the report page
    @GetMapping("/Report")
    public String showReports(Model model) {
        List<MonthlyRevenue> monthlyRevenues = monthlyRevenueService.getAllMonthlyRevenues();
        model.addAttribute("monthlyRevenues", monthlyRevenues);
        return "Report"; //report.html inside templates folder
    }

    // Optional: Endpoint to generate reports dynamically
    @GetMapping("/reports/generate")
    public String generateReport(@RequestParam String periodType, Model model) {
        FinancialReportDTO report = paymentService.generateReport(periodType);
        model.addAttribute("report", report);
        
        List<MonthlyRevenue> monthlyRevenues = monthlyRevenueService.getAllMonthlyRevenues();
        model.addAttribute("monthlyRevenues", monthlyRevenues);
        
        return "Report"; // Returns same page with data
    }

    // API endpoints for monthly revenue management
    @GetMapping("/api/monthly-revenue")
    @ResponseBody
    public ResponseEntity<List<MonthlyRevenue>> getAllMonthlyRevenues() {
        List<MonthlyRevenue> revenues = monthlyRevenueService.getAllMonthlyRevenues();
        return ResponseEntity.ok(revenues);
    }

    @GetMapping("/api/monthly-revenue/{id}")
    @ResponseBody
    public ResponseEntity<MonthlyRevenue> getMonthlyRevenueById(@PathVariable Long id) {
        Optional<MonthlyRevenue> revenue = monthlyRevenueService.getMonthlyRevenueById(id);
        return revenue.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/api/monthly-revenue/generate")
    @ResponseBody
    public ResponseEntity<MonthlyRevenue> generateMonthlyRevenue(@RequestParam String yearMonth) {
        try {
            YearMonth ym = YearMonth.parse(yearMonth);
            MonthlyRevenue revenue = monthlyRevenueService.createOrUpdateMonthlyRevenue(ym);
            return ResponseEntity.ok(revenue);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/api/monthly-revenue/{id}")
    @ResponseBody
    public ResponseEntity<MonthlyRevenue> updateMonthlyRevenue(@PathVariable Long id, @RequestBody MonthlyRevenue revenue) {
        try {
            MonthlyRevenue updated = monthlyRevenueService.updateMonthlyRevenue(id, revenue);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/api/monthly-revenue/{id}")
    @ResponseBody
    public ResponseEntity<Void> deleteMonthlyRevenue(@PathVariable Long id) {
        try {
            monthlyRevenueService.deleteMonthlyRevenue(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/api/monthly-revenue/{id}/notes")
    @ResponseBody
    public ResponseEntity<MonthlyRevenue> addNotes(@PathVariable Long id, @RequestParam String notes) {
        try {
            MonthlyRevenue revenue = monthlyRevenueService.addNotes(id, notes);
            return ResponseEntity.ok(revenue);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
