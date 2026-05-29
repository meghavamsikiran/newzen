package com.ems.service;

import java.time.LocalDate;
import java.util.List;
import com.ems.entity.EmpExpenditure;

public interface EmpExpenditureService {
    void saveExpenditure(EmpExpenditure expenditure);
    List<EmpExpenditure> getExpenditureByEmployeeAndDateRange(int employeeId, LocalDate startDate, LocalDate endDate);
    List<EmpExpenditure> getAllEmpExpenditures();
    EmpExpenditure findById(int id);
    void deleteExpenditure(int id);
}
