package com.ems.controller;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ems.entity.EmpExpenditure;
import com.ems.entity.Employee;
import com.ems.entity.OtherExpenditure;
import com.ems.entity.Seller;
import com.ems.entity.SellerExpenditure;
import com.ems.service.EmpService;
import com.ems.service.OtherExpenditureService;
import com.ems.service.SellerExpenditureService;
import com.ems.service.SellerService;
import com.ems.service.EmpExpenditureService;

@Controller
public class ExpenditureController {

    @Autowired
    private EmpService employeeService;

    @Autowired
    private SellerService sellerService;

    @Autowired
    private EmpExpenditureService empExpenditureService;

    @Autowired
    private SellerExpenditureService sellerExpenditureService;

    @Autowired
    private OtherExpenditureService otherExpenditureService;

    @GetMapping("/addexpenditures")
    public String showExpenditureForm(Model model) {
        List<Employee> employees = employeeService.getAllEmp();
        List<Seller> sellers = sellerService.getAllSellers();
        model.addAttribute("employees", employees);
        model.addAttribute("sellers", sellers);
        return "addexpenditures";
    }

    @PostMapping("/empexpenditures")
    public String submitEmpExpenditureForm(@RequestParam("employeeId") int employeeId,
                                           @RequestParam("date") String date,
                                           @RequestParam("advanceAmount") double advanceAmount,
                                           RedirectAttributes redirectAttrs) {
        if (advanceAmount < 0) {
            redirectAttrs.addFlashAttribute("error", "Advance amount cannot be negative.");
            return "redirect:/addexpenditures";
        }
        LocalDate expenditureDate = LocalDate.parse(date);
        EmpExpenditure expenditure = new EmpExpenditure();
        expenditure.setEmployee(employeeService.getEmpById(employeeId));
        expenditure.setExpenditureDate(expenditureDate);
        expenditure.setAdvanceAmount(advanceAmount);
        empExpenditureService.saveExpenditure(expenditure);
        redirectAttrs.addFlashAttribute("success", "Employee expenditure added successfully.");
        return "redirect:/addexpenditures";
    }

    @PostMapping("/sellerexpenditures")
    public String submitSellerExpenditureForm(@RequestParam("sellerId") int sellerId,
                                              @RequestParam("date") String date,
                                              @RequestParam("expenditureAmount") double expenditureAmount,
                                              RedirectAttributes redirectAttrs) {
        if (expenditureAmount < 0) {
            redirectAttrs.addFlashAttribute("error", "Expenditure amount cannot be negative.");
            return "redirect:/addexpenditures";
        }
        LocalDate expenditureDate = LocalDate.parse(date);
        Seller seller = sellerService.findById(sellerId);
        SellerExpenditure expenditure = new SellerExpenditure();
        expenditure.setSeller(seller);
        expenditure.setDate(expenditureDate);
        expenditure.setExpenditureAmount(expenditureAmount);
        sellerExpenditureService.saveExpenditure(expenditure);
        redirectAttrs.addFlashAttribute("success", "Seller expenditure added successfully.");
        return "redirect:/addexpenditures";
    }

    @GetMapping("/otherexpenditures")
    public String otherExpenditures(Model model) {
        List<OtherExpenditure> otherExpenditures = otherExpenditureService.getAllOtherExpenditures();
        model.addAttribute("otherExpenditures", otherExpenditures);
        return "otherexpenditures";
    }

    @PostMapping("/otherexpenditures")
    public String submitOtherExpenditureForm(@RequestParam("name") String name,
                                             @RequestParam("date") String date,
                                             @RequestParam("expenditureAmount") double expenditureAmount,
                                             RedirectAttributes redirectAttrs) {
        if (expenditureAmount < 0) {
            redirectAttrs.addFlashAttribute("error", "Expenditure amount cannot be negative.");
            return "redirect:/otherexpenditures";
        }
        LocalDate expenditureDate = LocalDate.parse(date);
        OtherExpenditure expenditure = new OtherExpenditure();
        expenditure.setName(name);
        expenditure.setDate(expenditureDate);
        expenditure.setExpenditureAmount(expenditureAmount);
        otherExpenditureService.saveExpenditure(expenditure);
        redirectAttrs.addFlashAttribute("success", "Other expenditure added successfully.");
        return "redirect:/otherexpenditures";
    }

    @GetMapping("/editexpenditures")
    public String editExpenditures(Model model) {
        List<Employee> employees = employeeService.getAllEmp();
        List<Seller> sellers = sellerService.getAllSellers();
        List<OtherExpenditure> otherExpenditures = otherExpenditureService.getAllOtherExpenditures();
        model.addAttribute("employees", employees);
        model.addAttribute("sellers", sellers);
        model.addAttribute("otherExpenditures", otherExpenditures);
        return "editexpenditures";
    }

    @PostMapping("/updateEmpExpenditures")
    public String updateEmpExpenditures(@RequestParam("empId") int empId,
                                        @RequestParam("empDate") String empDate,
                                        @RequestParam("empAmount") double empAmount,
                                        RedirectAttributes redirectAttrs) {
        if (empAmount < 0) {
            redirectAttrs.addFlashAttribute("error", "Advance amount cannot be negative.");
            return "redirect:/editexpenditures";
        }
        LocalDate expenditureDate = LocalDate.parse(empDate);
        EmpExpenditure expenditure = empExpenditureService.findById(empId);
        expenditure.setExpenditureDate(expenditureDate);
        expenditure.setAdvanceAmount(empAmount);
        empExpenditureService.saveExpenditure(expenditure);
        redirectAttrs.addFlashAttribute("success", "Employee expenditure updated successfully.");
        return "redirect:/editexpenditures";
    }

    @PostMapping("/updateSellerExpenditures")
    public String updateSellerExpenditures(@RequestParam("sellerId") int sellerId,
                                           @RequestParam("sellerDate") String sellerDate,
                                           @RequestParam("sellerAmount") double sellerAmount,
                                           RedirectAttributes redirectAttrs) {
        if (sellerAmount < 0) {
            redirectAttrs.addFlashAttribute("error", "Expenditure amount cannot be negative.");
            return "redirect:/editexpenditures";
        }
        LocalDate expenditureDate = LocalDate.parse(sellerDate);
        SellerExpenditure expenditure = sellerExpenditureService.findById(sellerId);
        expenditure.setDate(expenditureDate);
        expenditure.setExpenditureAmount(sellerAmount);
        sellerExpenditureService.saveExpenditure(expenditure);
        redirectAttrs.addFlashAttribute("success", "Seller expenditure updated successfully.");
        return "redirect:/editexpenditures";
    }

    @PostMapping("/updateOtherExpenditures")
    public String updateOtherExpenditures(@RequestParam("otherId") int otherId,
                                          @RequestParam("otherDate") String otherDate,
                                          @RequestParam("otherAmount") double otherAmount,
                                          RedirectAttributes redirectAttrs) {
        if (otherAmount < 0) {
            redirectAttrs.addFlashAttribute("error", "Expenditure amount cannot be negative.");
            return "redirect:/editexpenditures";
        }
        LocalDate expenditureDate = LocalDate.parse(otherDate);
        OtherExpenditure expenditure = otherExpenditureService.findById(otherId);
        expenditure.setDate(expenditureDate);
        expenditure.setExpenditureAmount(otherAmount);
        otherExpenditureService.saveExpenditure(expenditure);
        redirectAttrs.addFlashAttribute("success", "Other expenditure updated successfully.");
        return "redirect:/editexpenditures";
    }

    @GetMapping("/expendituresreport")
    public String expendituresReport(Model model) {
        List<EmpExpenditure> empExpenditures = empExpenditureService.getAllEmpExpenditures();
        List<SellerExpenditure> sellerExpenditures = sellerExpenditureService.getAllSellerExpenditures();
        List<OtherExpenditure> otherExpenditures = otherExpenditureService.getAllOtherExpenditures();
        model.addAttribute("empExpenditures", empExpenditures);
        model.addAttribute("sellerExpenditures", sellerExpenditures);
        model.addAttribute("otherExpenditures", otherExpenditures);
        return "expendituresreport";
    }

    @GetMapping("/download-expenditures-report")
    public ResponseEntity<byte[]> downloadExpendituresReport() {
        List<EmpExpenditure> empExpenditures = empExpenditureService.getAllEmpExpenditures();
        List<SellerExpenditure> sellerExpenditures = sellerExpenditureService.getAllSellerExpenditures();
        List<OtherExpenditure> otherExpenditures = otherExpenditureService.getAllOtherExpenditures();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (OutputStreamWriter writer = new OutputStreamWriter(baos);) {
            writer.write("\"Id\",\"Employee Name\",\"Expenditure Date\",\"Advance Amount\"\n");
            for (EmpExpenditure expenditure : empExpenditures) {
                writer.write(String.format("\"%d\",\"%s\",\"%s\",\"%.2f\"\n",
                        expenditure.getId(), expenditure.getEmployee().getName(), expenditure.getExpenditureDate(), expenditure.getAdvanceAmount()));
            }
            writer.write("\n\"Id\",\"Seller Name\",\"Expenditure Date\",\"Expenditure Amount\"\n");
            for (SellerExpenditure expenditure : sellerExpenditures) {
                writer.write(String.format("\"%d\",\"%s\",\"%s\",\"%.2f\"\n",
                        expenditure.getId(), expenditure.getSeller().getName(), expenditure.getDate(), expenditure.getExpenditureAmount()));
            }
            writer.write("\n\"Id\",\"Name\",\"Expenditure Date\",\"Expenditure Amount\"\n");
            for (OtherExpenditure expenditure : otherExpenditures) {
                writer.write(String.format("\"%d\",\"%s\",\"%s\",\"%.2f\"\n",
                        expenditure.getUid(), expenditure.getName(), expenditure.getDate(), expenditure.getExpenditureAmount()));
            }
        } catch (IOException e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        byte[] csvBytes = baos.toByteArray();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDisposition(ContentDisposition.attachment().filename("expenditures_report.csv").build());
        return new ResponseEntity<>(csvBytes, headers, HttpStatus.OK);
    }

    @PostMapping("/deleteEmpExpenditure/{id}")
    public String deleteEmpExpenditure(@PathVariable int id, RedirectAttributes redirectAttrs) {
        try {
            empExpenditureService.deleteExpenditure(id);
            redirectAttrs.addFlashAttribute("success", "Employee expenditure deleted successfully");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "Cannot delete expenditure: " + e.getMessage());
        }
        return "redirect:/expendituresreport";
    }

    @PostMapping("/deleteSellerExpenditure/{id}")
    public String deleteSellerExpenditure(@PathVariable int id, RedirectAttributes redirectAttrs) {
        try {
            sellerExpenditureService.deleteExpenditure(id);
            redirectAttrs.addFlashAttribute("success", "Seller expenditure deleted successfully");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "Cannot delete expenditure: " + e.getMessage());
        }
        return "redirect:/expendituresreport";
    }

    @PostMapping("/deleteOtherExpenditure/{id}")
    public String deleteOtherExpenditure(@PathVariable int id, RedirectAttributes redirectAttrs) {
        try {
            otherExpenditureService.deleteExpenditure(id);
            redirectAttrs.addFlashAttribute("success", "Other expenditure deleted successfully");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "Cannot delete expenditure: " + e.getMessage());
        }
        return "redirect:/expendituresreport";
    }
}
