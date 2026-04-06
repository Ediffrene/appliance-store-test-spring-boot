package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDTO;
import com.epam.rd.autocode.assessment.appliances.mapper.EmployeeMapper;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository, EmployeeMapper employeeMapper) {
        this.employeeRepository = employeeRepository;
        this.employeeMapper = employeeMapper;
    }

    @Transactional
    @Override
    public void hireEmployee(EmployeeDTO employee, String password) {
        Employee employeeRep = employeeMapper.toEntity(employee);
        employeeMapper.addSecuredFields(employeeRep, password);
        employeeRepository.save(employeeRep);
    }

    @Transactional
    @Override
    public void updateEmployeeDetails(EmployeeDTO employee) {
        Employee existing = employeeRepository.findById(employee.getId())
                .orElseThrow(() -> new EntityNotFoundException("Employee not found"));

        existing.setName(employee.getName());
        existing.setEmail(employee.getEmail());
        existing.setDepartment(employee.getDepartment());

        employeeRepository.save(existing);
    }

    @Transactional
    @Override
    public void fireEmployee(EmployeeDTO employee) {
        if (employee.getId() == null) {
            throw new EntityNotFoundException("Employee not found");
        }
        if (!employeeRepository.existsById(employee.getId())) {
            throw new EntityNotFoundException("Employee with id " + employee.getId() + " not found");
        }
        employeeRepository.deleteById(employee.getId());
    }

    @Override
    public EmployeeDTO getEmployee(Long id) {
        return employeeMapper.toDto(employeeRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Employee not found")));
    }

    @Override
    public List<EmployeeDTO> getAllEmployee() {
        return employeeRepository.findAll().stream()
                .map(employeeMapper::toDto)
                .collect(Collectors.toList());
    }

}
