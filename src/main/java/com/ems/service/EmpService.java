package com.ems.service;

import java.util.List;
import com.ems.entity.Employee;

public interface EmpService {
    void addEmp(Employee e);
    List<Employee> getAllEmp();
    Employee getEmpById(int id);
    void updateEmp(Employee e);
    void deleteEmp(int id);
}
