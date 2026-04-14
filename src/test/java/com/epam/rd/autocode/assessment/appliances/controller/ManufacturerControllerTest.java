package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDTO;
import com.epam.rd.autocode.assessment.appliances.repository.*;
import com.epam.rd.autocode.assessment.appliances.security.JwtFilter;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ManufacturerController.class)
@AutoConfigureMockMvc(addFilters = false)
class ManufacturerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ManufacturerService manufacturerService;

    private ManufacturerDTO manufacturer;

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
        manufacturer = new ManufacturerDTO();
        manufacturer.setId(1L);
        manufacturer.setName("Bosch");
    }

    @Test
    @WithMockUser(roles = "AD")
    void shouldReturnManufacturersPage() throws Exception {
        when(manufacturerService.getAllManufacturer(0, 10, "id,asc"))
                .thenReturn(new PageImpl<>(List.of(manufacturer)));

        mockMvc.perform(get("/manufacturers"))
                .andExpect(status().isOk())
                .andExpect(view().name("manufacture/manufacturers"))
                .andExpect(model().attributeExists("manufacturersPage"))
                .andExpect(model().attributeExists("manufacturers"))
                .andExpect(model().attribute("currentPage", 0))
                .andExpect(model().attribute("size", 10))
                .andExpect(model().attribute("sort", "id,asc"));
    }

    @Test
    @WithMockUser(roles = "AD")
    void shouldPassParamsToService() throws Exception {
        when(manufacturerService.getAllManufacturer(1, 5, "name,desc"))
                .thenReturn(Page.empty());

        mockMvc.perform(get("/manufacturers")
                        .param("page", "1")
                        .param("size", "5")
                        .param("sort", "name,desc"))
                .andExpect(status().isOk());

        verify(manufacturerService).getAllManufacturer(1, 5, "name,desc");
    }

    @Test
    @WithMockUser(roles = "AD")
    void shouldOpenAddPage() throws Exception {
        mockMvc.perform(get("/manufacturers/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("manufacture/newManufacturer"))
                .andExpect(model().attributeExists("manufacturer"));
    }

    @Test
    @WithMockUser(roles = "AD")
    void shouldCreateManufacturer() throws Exception {
        mockMvc.perform(post("/manufacturers/add-manufacturer")
                        .param("name", "Samsung"))
                .andExpect(status().is3xxRedirection());

        verify(manufacturerService).createManufacturer(any());
    }

    @Test
    @WithMockUser(roles = "AD")
    void shouldNotCreateWhenInvalid() throws Exception {
        mockMvc.perform(post("/manufacturers/add-manufacturer")
                        .param("name", ""))
                .andExpect(status().isOk());

        verify(manufacturerService, never()).createManufacturer(any());
    }

    @Test
    @WithMockUser(roles = "AD")
    void shouldDeleteManufacturer() throws Exception {
        when(manufacturerService.getManufacturer(1L)).thenReturn(manufacturer);

        mockMvc.perform(get("/manufacturers/1/delete"))
                .andExpect(status().is3xxRedirection());

        verify(manufacturerService).removeManufacturer(manufacturer);
    }

    @Test
    @WithMockUser(roles = "EM")
    void shouldOpenEditPage() throws Exception {
        when(manufacturerService.getManufacturer(1L)).thenReturn(manufacturer);

        mockMvc.perform(get("/manufacturers/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("manufacture/updateManufacturer"))
                .andExpect(model().attributeExists("manufacturer"));
    }

    @Test
    @WithMockUser(roles = "AD")
    void shouldUpdateManufacturer() throws Exception {
        mockMvc.perform(post("/manufacturers/update")
                        .param("id", "1")
                        .param("name", "LG"))
                .andExpect(status().is3xxRedirection());

        verify(manufacturerService).updateManufacturerDetails(any());
    }

    @Test
    @WithMockUser(roles = "AD")
    void shouldNotUpdateWhenInvalid() throws Exception {
        mockMvc.perform(post("/manufacturers/update")
                        .param("name", ""))
                .andExpect(status().isOk());

        verify(manufacturerService, never()).updateManufacturerDetails(any());
    }

}
