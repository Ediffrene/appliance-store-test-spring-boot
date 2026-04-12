package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.config.PasswordValidator;
import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDTO;
import com.epam.rd.autocode.assessment.appliances.exception.NotFoundException;
import com.epam.rd.autocode.assessment.appliances.exception.ValidationException;
import com.epam.rd.autocode.assessment.appliances.mapper.EmployeeMapper;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;
    private final PasswordValidator passwordValidator;
    private final PasswordEncoder passwordEncoder;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository, EmployeeMapper employeeMapper, PasswordValidator passwordValidator, PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.employeeMapper = employeeMapper;
        this.passwordValidator = passwordValidator;
        this.passwordEncoder = passwordEncoder;
    }

    @Loggable
    @Transactional
    @Override
    public void hireEmployee(EmployeeDTO employee, String password) {
        Employee employeeRep = employeeMapper.toEntity(employee);
        addSecuredFields(employeeRep, password);
        employeeRepository.save(employeeRep);
    }

    @Loggable
    @Transactional
    @Override
    public void updateEmployeeDetails(EmployeeDTO employee) {
        Employee existing = employeeRepository.findById(employee.getId())
                .orElseThrow(() -> new NotFoundException("employee.notfound"));

        existing.setName(employee.getName());
        existing.setEmail(employee.getEmail());
        existing.setDepartment(employee.getDepartment());

        employeeRepository.save(existing);
    }

    @Loggable
    @Transactional
    @Override
    public void fireEmployee(EmployeeDTO employee) {
        if (employee.getId() == null) {
            throw new NotFoundException("employee.notfound");
        }
        if (!employeeRepository.existsById(employee.getId())) {
            throw new NotFoundException("employee.notfound.by.id", employee.getId());
        }
        employeeRepository.deleteById(employee.getId());
    }

    @Loggable
    @Override
    public EmployeeDTO getEmployee(Long id) {
        return employeeMapper.toDto(employeeRepository.findById(id).orElseThrow(() -> new NotFoundException("employee.notfound")));
    }

    @Loggable
    @Override
    public Page<EmployeeDTO> getAllEmployee(int page, int size, String sort) {
        return employeeRepository.findAll(buildPageable(page, size, sort))
                .map(employeeMapper::toDto);
    }

    @Loggable
    @Override
    public List<EmployeeDTO> getAllEmployee() {
        return employeeRepository.findAll().stream()
                .map(employeeMapper::toDto)
                .collect(Collectors.toList());
    }

    private void addSecuredFields(Employee employee, String password){
        if (!passwordValidator.isValid(password)) {
            throw new ValidationException("password.invalid");
        }
        String hashed = passwordEncoder.encode(password);
        employee.setPassword(hashed);
    }

    private Pageable buildPageable(int page, int size, String sort) {
        String[] parts = sort.split(",");
        String field = parts[0];
        String direction = parts.length > 1 ? parts[1] : "asc";

        Sort.Direction dir = direction.equalsIgnoreCase("asc")
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        return PageRequest.of(page, size, Sort.by(dir, field));
    }

}
