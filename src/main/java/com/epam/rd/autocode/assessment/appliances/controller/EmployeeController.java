package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDTO;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Secured("ROLE_AD")
@Controller
@RequestMapping("/employees")
@Validated
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @Loggable
    @GetMapping
    public String getEmployees(Model model) {
        model.addAttribute("employees", employeeService.getAllEmployee());
        return "employee/employees";
    }

    @Loggable
    @GetMapping("/add")
    public String addEmployeePage(Model model) {
        model.addAttribute("employee", new EmployeeDTO());
        return "employee/newEmployee";
    }

    @Loggable
    @PostMapping("/add-employee")
    public String addEmployee(EmployeeDTO employee, String password) {
        employeeService.hireEmployee(employee, password);
        return "redirect:/employees";
    }

    @Loggable
    @GetMapping("/{id}/delete")
    public String deleteEmployee(@PathVariable Long id) {
        EmployeeDTO employee = employeeService.getEmployee(id);
        employeeService.fireEmployee(employee);
        return "redirect:/employees";
    }

}
