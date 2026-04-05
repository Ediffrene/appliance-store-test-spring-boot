package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Transactional
    @Override
    public void hireEmployee(Employee employee) {
        employeeRepository.save(employee);
    }

    @Transactional
    @Override
    public void updateEmployeeDetails(Employee employee) {
        if (employee.getId() == null) {
            throw new EntityNotFoundException("Employee not found");
        }
        if (!employeeRepository.existsById(employee.getId())) {
            throw new EntityNotFoundException("Employee with id " + employee.getId() + " not found");
        }
        employeeRepository.save(employee);
    }

    @Transactional
    @Override
    public void fireEmployee(Employee employee) {
        if (employee.getId() == null) {
            throw new EntityNotFoundException("Employee not found");
        }
        if (!employeeRepository.existsById(employee.getId())) {
            throw new EntityNotFoundException("Employee with id " + employee.getId() + " not found");
        }
        employeeRepository.delete(employee);
    }

    @Override
    public Employee getEmployee(Long id) {
        return employeeRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Employee not found"));
    }

    @Override
    public List<Employee> getAllEmployee() {
        return employeeRepository.findAll();
    }
}
