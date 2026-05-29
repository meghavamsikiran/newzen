package com.ems.service.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ems.entity.EmpExpenditure;
import com.ems.entity.Employee;
import com.ems.repository.EmpExpenditureRepo;
import com.ems.repository.EmpRepo;
import com.ems.service.EmpExpenditureService;

@Service
@Transactional
public class EmpExpenditureServiceImpl implements EmpExpenditureService {
    
    @Autowired
    private EmpExpenditureRepo expenditureRepo;
    
    @Autowired
    private EmpRepo employeeRepository;
    
    @Override
    public void saveExpenditure(EmpExpenditure expenditure) {
        expenditureRepo.save(expenditure);
    }
    
    @Override
    public List<EmpExpenditure> getExpenditureByEmployeeAndDateRange(int employeeId, LocalDate startDate, LocalDate endDate) {
        return expenditureRepo.findByEmployeeAndDateRange(employeeId, startDate, endDate);
    }
    
    @Override
    public List<EmpExpenditure> getAllEmpExpenditures() {
        return expenditureRepo.findAll();
    }

    @Override
    public EmpExpenditure findById(int id) {
        Optional<EmpExpenditure> expenditure = expenditureRepo.findById(id);
        if (expenditure.isPresent()) {
            EmpExpenditure empExpenditure = expenditure.get();
            int employeeId = empExpenditure.getEmployee().getId();
            Employee employee = employeeRepository.findById(employeeId).orElse(null);
            empExpenditure.setEmployee(employee);
            return empExpenditure;
        }
        return null;
    }

    @Override
    public void deleteExpenditure(int id) {
        expenditureRepo.deleteById(id);
    }
}
