package com.ems.controller;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.ems.entity.Attendance;
import com.ems.entity.AttendanceDetails;
import com.ems.entity.EmpExpenditure;
import com.ems.entity.Employee;
import com.ems.service.AttendanceService;
import com.ems.service.EmpExpenditureService;
import com.ems.service.EmpService;

@Controller
public class BalanceController {

    @Autowired
    private EmpService employeeService;

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private EmpExpenditureService empExpenditureService;

    @GetMapping("/balance")
    public String displayBalance(@RequestParam(name = "month", required = false) Integer month,
                                 @RequestParam(name = "year", required = false) Integer year,
                                 Model model) {
        LocalDate currentDate = LocalDate.now();
        int selectedMonth = (month != null) ? month : currentDate.getMonthValue();
        int selectedYear = (year != null) ? year : currentDate.getYear();

        List<Employee> employees = employeeService.getAllEmp();
        List<Attendance> attendances = attendanceService.getAttendanceByMonthAndYear(selectedMonth, selectedYear);

        Map<Integer, Double> totalHoursMap = new HashMap<>();
        for (Attendance attendance : attendances) {
            for (AttendanceDetails detail : attendance.getAttendanceDetails()) {
                totalHoursMap.put(detail.getEmployeeId(), totalHoursMap.getOrDefault(detail.getEmployeeId(), 0.0) + detail.getTotalHoursWorked());
            }
        }

        Map<Integer, Double> totalAdvanceMap = new HashMap<>();
        LocalDate startDate = LocalDate.of(selectedYear, selectedMonth, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
        for (Employee employee : employees) {
            List<EmpExpenditure> expenditures = empExpenditureService.getExpenditureByEmployeeAndDateRange(employee.getId(), startDate, endDate);
            double totalAdvance = expenditures.stream().mapToDouble(EmpExpenditure::getAdvanceAmount).sum();
            totalAdvanceMap.put(employee.getId(), totalAdvance);
        }

        model.addAttribute("employees", employees);
        model.addAttribute("totalHoursMap", totalHoursMap);
        model.addAttribute("totalAdvanceMap", totalAdvanceMap);
        model.addAttribute("currentMonth", selectedMonth);
        model.addAttribute("currentYear", selectedYear);
        model.addAttribute("daysInMonth", startDate.lengthOfMonth());

        return "balance";
    }

    @GetMapping("/download-balance-report")
    public ResponseEntity<byte[]> downloadBalanceReport(@RequestParam(name = "month", required = false) Integer month,
                                                        @RequestParam(name = "year", required = false) Integer year) {
        LocalDate currentDate = LocalDate.now();
        int selectedMonth = (month != null) ? month : currentDate.getMonthValue();
        int selectedYear = (year != null) ? year : currentDate.getYear();

        List<Employee> employees = employeeService.getAllEmp();
        List<Attendance> attendances = attendanceService.getAttendanceByMonthAndYear(selectedMonth, selectedYear);

        Map<Integer, Double> totalHoursMap = new HashMap<>();
        for (Attendance attendance : attendances) {
            for (AttendanceDetails detail : attendance.getAttendanceDetails()) {
                totalHoursMap.put(detail.getEmployeeId(), totalHoursMap.getOrDefault(detail.getEmployeeId(), 0.0) + detail.getTotalHoursWorked());
            }
        }

        Map<Integer, Double> totalAdvanceMap = new HashMap<>();
        LocalDate startDate = LocalDate.of(selectedYear, selectedMonth, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
        int daysInMonth = startDate.lengthOfMonth();
        
        for (Employee employee : employees) {
            List<EmpExpenditure> expenditures = empExpenditureService.getExpenditureByEmployeeAndDateRange(employee.getId(), startDate, endDate);
            double totalAdvance = expenditures.stream().mapToDouble(EmpExpenditure::getAdvanceAmount).sum();
            totalAdvanceMap.put(employee.getId(), totalAdvance);
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (OutputStreamWriter writer = new OutputStreamWriter(baos)) {
            writer.write("\"Emp ID\",\"Name\",\"Hours Worked\",\"Advance Amount\",\"Balance\"\n");
            for (Employee employee : employees) {
                double hours = totalHoursMap.getOrDefault(employee.getId(), 0.0);
                double advance = totalAdvanceMap.getOrDefault(employee.getId(), 0.0);
                double balance = 0.0;
                if (employee.getSlab() > 0) {
                    balance = (employee.getSalary() / (daysInMonth * employee.getSlab())) * hours - advance;
                }
                writer.write(String.format("\"%d\",\"%s\",\"%.2f\",\"%.2f\",\"%.2f\"\n",
                        employee.getId(), employee.getName(), hours, advance, balance));
            }
        } catch (IOException e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }

        byte[] csvBytes = baos.toByteArray();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "payroll_balance_report_" + selectedYear + "_" + selectedMonth + ".csv");
        return new ResponseEntity<>(csvBytes, headers, HttpStatus.OK);
    }
}
