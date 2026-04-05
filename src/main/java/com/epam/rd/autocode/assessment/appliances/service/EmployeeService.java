package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.Employee;

import java.util.List;

public interface EmployeeService {

    void hireEmployee(Employee employee);
    void updateEmployeeDetails(Employee employee);
    void fireEmployee(Employee employee);
    Employee getEmployee (Long id);

    List<Employee> getAllEmployee();
}
