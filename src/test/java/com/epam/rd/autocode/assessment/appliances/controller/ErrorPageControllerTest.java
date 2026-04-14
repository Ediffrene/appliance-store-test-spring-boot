package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.repository.*;
import com.epam.rd.autocode.assessment.appliances.security.JwtFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ErrorPageController.class)
@AutoConfigureMockMvc(addFilters = false)
class ErrorPageControllerTest {

    @Autowired
    private MockMvc mockMvc;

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

    @Test
    @WithMockUser
    void accessDenied_shouldReturnView403() throws Exception {
        mockMvc.perform(get("/error/403"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void notFound_shouldReturnView404() throws Exception {
        mockMvc.perform(get("/error/404"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void serverError_shouldReturnView500() throws Exception {
        mockMvc.perform(get("/error/500"))
                .andExpect(status().isOk());
    }
}
