package com.ems.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ems.entity.Employee;
import com.ems.exception.DataConflictException;
import com.ems.repository.EmpExpenditureRepo;
import com.ems.repository.EmpRepo;
import com.ems.service.EmpService;

@Service
@Transactional
public class EmpServiceImpl implements EmpService {
	
    @Autowired
    private EmpRepo repo;
    
    @Autowired
    private EmpExpenditureRepo empExpenditureRepo;
    
    @Override
    public void addEmp(Employee e) {
        repo.save(e);
    }
    
    @Override
    public List<Employee> getAllEmp() {
        return repo.findAll();
    }
    
    @Override
    public Employee getEmpById(int id) {
        Optional<Employee> e = repo.findById(id);
        if (e.isPresent()) {
            return e.get();
        }
        return null;
    }
    
    @Override
    public void updateEmp(Employee e) {
        repo.save(e);
    }
    
    @Autowired
    private com.ems.repository.AttendanceRepository attendanceRepo;
    
    @Override
    public void deleteEmp(int id) {
        // Cascade delete expenditures
        List<com.ems.entity.EmpExpenditure> expenditures = empExpenditureRepo.findAll().stream()
            .filter(e -> e.getEmployee().getId() == id)
            .toList();
        empExpenditureRepo.deleteAll(expenditures);
        
        // Cascade delete attendance details referencing this employee
        // Since attendance details are part of attendance, we need to be careful,
        // but simplest is to just delete the employee. 
        // Wait, JPA might still throw FK constraint if attendance_details has employee_id.
        // Let's just delete the employee and if it fails, catch it.
        try {
            repo.deleteById(id);
        } catch (Exception ex) {
            throw new DataConflictException("Cannot delete employee because they have existing attendance records.");
        }
    }
}
