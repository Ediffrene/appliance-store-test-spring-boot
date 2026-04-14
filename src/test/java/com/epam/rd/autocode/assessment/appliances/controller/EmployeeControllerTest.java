package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDTO;
import com.epam.rd.autocode.assessment.appliances.repository.*;
import com.epam.rd.autocode.assessment.appliances.security.JwtFilter;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.PageImpl;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.List;
import java.util.Locale;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeController.class)
@AutoConfigureMockMvc(addFilters = false)
@WithMockUser(roles = "AD")
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

    @MockBean
    private MessageSource messageSource;

    private EmployeeDTO employee;

    @MockBean
    private JwtFilter jwtFilter;

    @MockBean
    private ClientRepository clientRepository;

    @MockBean
    private EmployeeRepository employeeRepository;

    @MockBean
    private ApplianceRepository applianceRepository;

    @MockBean
    private ManufacturerRepository manufacturerRepository;

    @MockBean
    private ApplianceInOrderRepository applianceInOrderRepository;

    @MockBean
    private OrdersRepository ordersRepository;

    @BeforeEach
    void init() {
        employee = new EmployeeDTO();
        employee.setId(1L);
        employee.setName("John");
        employee.setEmail("john@test.com");
    }

    @Test
    @WithMockUser(roles = "AD")
    void getEmployees_pageLoads() throws Exception {

        when(employeeService.getAllEmployee(0, 10, "id,asc"))
                .thenReturn(new PageImpl<>(List.of(employee)));

        mockMvc.perform(get("/employees"))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/employees"))
                .andExpect(model().attributeExists("employeesPage"))
                .andExpect(model().attributeExists("employees"))
                .andExpect(model().attribute("currentPage", 0))
                .andExpect(model().attribute("size", 10))
                .andExpect(model().attribute("sort", "id,asc"));

        verify(employeeService).getAllEmployee(0, 10, "id,asc");
    }

    @Test
    @WithMockUser(roles = "AD")
    void getEmployees_customPagingWorks() throws Exception {

        when(employeeService.getAllEmployee(2, 5, "name,desc"))
                .thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/employees")
                        .param("page", "2")
                        .param("size", "5")
                        .param("sort", "name,desc"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("currentPage", 2))
                .andExpect(model().attribute("size", 5))
                .andExpect(model().attribute("sort", "name,desc"));

        verify(employeeService).getAllEmployee(2, 5, "name,desc");
    }

    @Test
    @WithMockUser(roles = "AD")
    void addEmployeePage_returnsForm() throws Exception {

        mockMvc.perform(get("/employees/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/newEmployee"))
                .andExpect(model().attributeExists("employee"));
    }

    @Test
    @WithMockUser(roles = "AD")
    void addEmployee_success() throws Exception {

        mockMvc.perform(post("/employees/add-employee")
                        .param("name", "John")
                        .param("email", "john@test.com")
                        .param("department", "department")
                        .param("password", "Secret123")
                        .param("confirmPassword", "Secret123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/employees"));

        verify(employeeService).hireEmployee(any(EmployeeDTO.class), eq("Secret123"));
    }

    @Test
    @WithMockUser(roles = "AD")
    void deleteEmployee_redirects() throws Exception {

        when(employeeService.getEmployee(1L)).thenReturn(employee);

        mockMvc.perform(get("/employees/1/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/employees"));

        verify(employeeService).fireEmployee(employee);
    }

    @Test
    @WithMockUser(roles = "AD")
    void editEmployee_returnsView() throws Exception {

        when(employeeService.getEmployee(1L)).thenReturn(employee);

        mockMvc.perform(get("/employees/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/updateEmployee"))
                .andExpect(model().attribute("employee", employee));
    }

    @Test
    @WithMockUser(roles = "AD")
    void updateEmployee_redirects() throws Exception {

        mockMvc.perform(post("/employees/update")
                        .param("id", "1")
                        .param("name", "Jane")
                        .param("email", "jane@test.com")
                        .param("department", "department"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        verify(employeeService).updateEmployeeDetails(any(EmployeeDTO.class));
    }

    @Test
    @WithMockUser(roles = "AD")
    void addEmployee_passwordTooShort() throws Exception {

        when(messageSource.getMessage(eq("password.invalid"), any(), any(Locale.class)))
                .thenReturn("invalid");

        mockMvc.perform(post("/employees/add-employee")
                        .param("name", "John")
                        .param("email", "john@test.com")
                        .param("password", "123")
                        .param("confirmPassword", "122")
                        .param("department", "department"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/employees"));

        verify(employeeService).hireEmployee(any(EmployeeDTO.class), eq("123"));
    }

}
