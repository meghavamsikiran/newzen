package com.ems.controller;

import com.ems.entity.EmpExpenditure;
import com.ems.entity.OtherExpenditure;
import com.ems.entity.SellerExpenditure;
import com.ems.service.EmpExpenditureService;
import com.ems.service.OtherExpenditureService;
import com.ems.service.SellerExpenditureService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Controller
public class AnalyticsController {

    @Autowired
    private EmpExpenditureService empExpService;
    @Autowired
    private SellerExpenditureService sellerExpService;
    @Autowired
    private OtherExpenditureService otherExpService;

    @GetMapping("/analytics")
    public String analyticsPage(HttpSession session) {
        if (session.getAttribute("username") == null) {
            return "redirect:/login";
        }
        return "analytics";
    }

    @GetMapping("/api/analytics/expenditures")
    @ResponseBody
    public Map<String, Double> getExpenditureData(@RequestParam(required = false) String startDate, 
                                                  @RequestParam(required = false) String endDate,
                                                  HttpSession session) {
        // Return empty if not authenticated to protect API
        if (session.getAttribute("username") == null) {
            return new HashMap<>();
        }

        LocalDate start = (startDate != null && !startDate.isEmpty()) ? LocalDate.parse(startDate) : LocalDate.of(2000, 1, 1);
        LocalDate end = (endDate != null && !endDate.isEmpty()) ? LocalDate.parse(endDate) : LocalDate.now().plusDays(1);

        double empTotal = 0;
        for (EmpExpenditure e : empExpService.getAllEmpExpenditures()) {
            if (e.getExpenditureDate() != null && !e.getExpenditureDate().isBefore(start) && !e.getExpenditureDate().isAfter(end)) {
                empTotal += e.getAdvanceAmount();
            }
        }

        double sellerTotal = 0;
        for (SellerExpenditure s : sellerExpService.getAllSellerExpenditures()) {
            if (s.getDate() != null && !s.getDate().isBefore(start) && !s.getDate().isAfter(end)) {
                sellerTotal += s.getExpenditureAmount();
            }
        }

        double otherTotal = 0;
        for (OtherExpenditure o : otherExpService.getAllOtherExpenditures()) {
            if (o.getDate() != null && !o.getDate().isBefore(start) && !o.getDate().isAfter(end)) {
                otherTotal += o.getExpenditureAmount();
            }
        }

        Map<String, Double> data = new HashMap<>();
        data.put("Employee Expenditures", Math.round(empTotal * 100.0) / 100.0);
        data.put("Seller Expenditures", Math.round(sellerTotal * 100.0) / 100.0);
        data.put("Other Expenditures", Math.round(otherTotal * 100.0) / 100.0);
        
        return data;
    }
}
