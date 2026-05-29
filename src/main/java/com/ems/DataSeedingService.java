package com.ems;

import com.ems.entity.*;
import com.ems.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

@Service
public class DataSeedingService {

    @Autowired private LoginService loginService;
    @Autowired private EmpService empService;
    @Autowired private SellerService sellerService;
    @Autowired private BillService billService;
    @Autowired private AttendanceService attendanceService;
    @Autowired private EmpExpenditureService empExpenditureService;
    @Autowired private SellerExpenditureService sellerExpenditureService;
    @Autowired private OtherExpenditureService otherExpenditureService;
    @Autowired private JdbcTemplate jdbcTemplate;

    @Transactional
    public void seedData() {
        // ALWAYS WIPE AND RESEED FOR TESTING
        System.out.println("⚠️ WIPING ENTIRE DATABASE FOR FRESH 15+ MONTH DATA SEED...");
        
        jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS = 0;");
        jdbcTemplate.execute("TRUNCATE TABLE attendance_details;");
        jdbcTemplate.execute("TRUNCATE TABLE attendance_status;");
        jdbcTemplate.execute("TRUNCATE TABLE attendance;");
        jdbcTemplate.execute("TRUNCATE TABLE bills;");
        jdbcTemplate.execute("TRUNCATE TABLE empexpenditures;");
        jdbcTemplate.execute("TRUNCATE TABLE sellerexpenditures;");
        jdbcTemplate.execute("TRUNCATE TABLE otherexpenditures;");
        jdbcTemplate.execute("TRUNCATE TABLE empdetails;");
        jdbcTemplate.execute("TRUNCATE TABLE sellerdetails;");
        jdbcTemplate.execute("TRUNCATE TABLE login;");
        jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS = 1;");

        // ── 1. Admin Login ──
        Login admin = new Login();
        admin.setUsername("admin");
        admin.setPassword("admin");
        loginService.save(admin);
        System.out.println("✅ Default admin user created (admin / admin).");

        // ── 2. Employees (Slabs must be 8 or 12) ──
        Employee emp8 = new Employee();
        emp8.setName("Priya Sharma");
        emp8.setAddress("Bangalore");
        emp8.setPhoneno("9988776655");
        emp8.setGovtidtype("PAN");
        emp8.setGovtidno("ABCDE1234F");
        emp8.setSlab(8);
        emp8.setSalary(30000);
        empService.addEmp(emp8);

        Employee emp12 = new Employee();
        emp12.setName("Rajesh Kumar");
        emp12.setAddress("Hyderabad");
        emp12.setPhoneno("9876543210");
        emp12.setGovtidtype("Aadhar");
        emp12.setGovtidno("1234-5678-9012");
        emp12.setSlab(12);
        emp12.setSalary(25000);
        empService.addEmp(emp12);

        System.out.println("✅ Employees created.");

        // ── 3. Sellers ──
        Seller seller1 = new Seller();
        seller1.setName("Ramu Traders");
        seller1.setAddress("Hyderabad");
        seller1.setPhoneno("9111222333");
        seller1.setGovtidtype("PAN");
        seller1.setGovtidno("LMNOP1234Q");
        sellerService.addSeller(seller1);

        System.out.println("✅ Sellers created.");

        // ── Generate Data from Jan 1 2025 to Apr 4 2026 ──
        LocalDate startDate = LocalDate.of(2025, 1, 1);
        LocalDate endDate = LocalDate.of(2026, 4, 4);

        Random random = new Random();
        List<Employee> allEmployees = empService.getAllEmp();

        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            // 4. Attendance (Every day except Sundays)
            if (date.getDayOfWeek().getValue() != 7) {
                Attendance att = new Attendance();
                att.setDate(date);
                Map<Integer, String> statuses = new HashMap<>();
                List<AttendanceDetails> details = new ArrayList<>();

                for (Employee emp : allEmployees) {
                    boolean isPresent = random.nextDouble() > 0.1; // 90% chance to be present
                    String status = isPresent ? "Present" : "Absent";
                    statuses.put(emp.getId(), status);
                    
                    if (isPresent) {
                        LocalTime inTime = LocalTime.of(8 + random.nextInt(2), random.nextInt(60));
                        LocalTime outTime = LocalTime.of(18 + random.nextInt(2), random.nextInt(60));
                        details.add(new AttendanceDetails(emp.getId(), inTime, outTime, att, status));
                    } else {
                        details.add(new AttendanceDetails(emp.getId(), null, null, att, status));
                    }
                }
                att.setStatuses(statuses);
                att.setAttendanceDetails(details);
                attendanceService.markAttendance(att);
            }

            // 5. Bills (2 times a week roughly)
            if (random.nextDouble() > 0.7) {
                Bill b = new Bill();
                b.setDate(date.toString());
                b.setName(seller1.getName());
                b.setPlace("Hyderabad");
                b.setVehicleNumber("TS09AB" + (1000 + random.nextInt(9000)));
                int fullWeight = 10000 + random.nextInt(5000);
                int emptyWeight = 4000 + random.nextInt(2000);
                int netWeight = fullWeight - emptyWeight;
                int bags = netWeight / 50;
                int reduction = bags * 1; // 1 kg per bag
                int finalWeight = netWeight - reduction;
                double rate = 20.0 + random.nextDouble() * 5;
                
                b.setFullVehicleWeight(fullWeight);
                b.setEmptyVehicleWeight(emptyWeight);
                b.setWeight(netWeight);
                b.setBags(bags);
                b.setReductionWeight(reduction);
                b.setFinalWeight(finalWeight);
                b.setRate(Math.round(rate * 100.0) / 100.0);
                b.setTotal(b.getFinalWeight() * b.getRate());
                b.setModeofpayment(random.nextBoolean() ? "Bank Transfer" : "Cash");
                b.setDateOfPayment(date.plusDays(random.nextInt(5)).toString());
                b.setInvoiceNumber("INV-" + date.getYear() + "-" + (100 + random.nextInt(900)));
                billService.addBill(b);
            }

            // 6. Emp Expenditures (Once a week roughly)
            if (random.nextDouble() > 0.85) {
                EmpExpenditure ex = new EmpExpenditure();
                ex.setEmployee(emp8); 
                ex.setExpenditureDate(date);
                ex.setAdvanceAmount(1000 + random.nextInt(4000));
                empExpenditureService.saveExpenditure(ex);
            }

            // 7. Seller Expenditures (Once a month roughly)
            if (random.nextDouble() > 0.95) {
                SellerExpenditure sx = new SellerExpenditure();
                sx.setSeller(seller1);
                sx.setDate(date);
                sx.setExpenditureAmount(5000 + random.nextInt(10000));
                sellerExpenditureService.saveExpenditure(sx);
            }

            // 8. Other Expenditures (Twice a month roughly)
            if (random.nextDouble() > 0.9) {
                OtherExpenditure ox = new OtherExpenditure();
                ox.setName("Office Supplies");
                ox.setDate(date);
                ox.setExpenditureAmount(500 + random.nextInt(2000));
                otherExpenditureService.saveExpenditure(ox);
            }
        }

        System.out.println("✅ 15+ Months of fresh realistic data seeded successfully.");
    }
}
