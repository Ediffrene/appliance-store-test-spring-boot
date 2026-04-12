package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDTO;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.context.MessageSource;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;

import java.util.Locale;

@Secured("ROLE_AD")
@Controller
@RequestMapping("/employees")
@Validated
public class EmployeeController {

    private final EmployeeService employeeService;
    private final MessageSource messageSource;

    public EmployeeController(EmployeeService employeeService, MessageSource messageSource) {
        this.employeeService = employeeService;
        this.messageSource = messageSource;
    }

    @Loggable
    @GetMapping
    public String getEmployees(@RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size,
                               @RequestParam(defaultValue = "id,asc") String sort,
                               Model model) {
        Page<EmployeeDTO> employeesPage = employeeService.getAllEmployee(page, size, sort);

        model.addAttribute("employeesPage", employeesPage);
        model.addAttribute("employees", employeesPage.getContent());

        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", employeesPage.getTotalPages());
        model.addAttribute("size", size);
        model.addAttribute("sort", sort);;
        
        return "employee/employees";
    }

    @Loggable
    @GetMapping("/add")
    public String addEmployeePage(Model model) {
        model.addAttribute("employee", new EmployeeDTO());
        return "employee/newEmployee";
    }

    @PostMapping("/add-employee")
    public String addEmployee(@Valid @ModelAttribute("employee") EmployeeDTO employee,
                              BindingResult bindingResult,
                              @RequestParam String password,
                              @RequestParam String confirmPassword,
                              Model model,
                              Locale locale) {

        if (password == null || password.length() < 6) {
            model.addAttribute("passwordError",
                    messageSource.getMessage("password.invalid", null, locale));
        }

        if (!password.equals(confirmPassword)) {
            model.addAttribute("confirmPasswordError",
                    messageSource.getMessage("password.mismatch", null, locale));
        }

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

    @Loggable
    @GetMapping("/{id}/edit")
    public String editEmployee(@PathVariable Long id, Model model) {

        EmployeeDTO employee = employeeService.getEmployee(id);
        model.addAttribute("employee", employee);

        return "employee/updateEmployee";
    }

    @Loggable
    @PostMapping("/update")
    public String updateEmployee(@Valid @ModelAttribute("employee") EmployeeDTO employee) {

        employeeService.updateEmployeeDetails(employee);

        return "redirect:/";
    }

}
