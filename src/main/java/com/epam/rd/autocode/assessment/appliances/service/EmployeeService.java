package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDTO;

import java.util.List;

public interface EmployeeService {

    void hireEmployee(EmployeeDTO employee, String password);
    void updateEmployeeDetails(EmployeeDTO employee);
    void fireEmployee(EmployeeDTO employee);
    EmployeeDTO getEmployee (Long id);

    List<EmployeeDTO> getAllEmployee();
}
