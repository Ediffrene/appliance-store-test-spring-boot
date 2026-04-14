package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDTO;
import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDTO;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.repository.*;
import com.epam.rd.autocode.assessment.appliances.security.JwtFilter;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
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

@WebMvcTest(ApplianceController.class)
@AutoConfigureMockMvc(addFilters = false)
class ApplianceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ApplianceService applianceService;

    @MockBean
    private ManufacturerService manufacturerService;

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

    private ApplianceDTO appliance;
    private ManufacturerDTO manufacturer;
    private Page<ApplianceDTO> page;

    @BeforeEach
    void setUp() {

        manufacturer = new ManufacturerDTO();
        manufacturer.setId(1L);
        manufacturer.setName("Samsung");

        appliance = new ApplianceDTO();
        appliance.setId(1L);
        appliance.setName("Fridge");
        appliance.setModel("FR-1");
        appliance.setCategory(Category.BIG.name());
        appliance.setPowerType(PowerType.ACCUMULATOR.name());

        page = new PageImpl<>(List.of(appliance));

        when(manufacturerService.getAllManufacturer()).thenReturn(List.of(manufacturer));
    }

    @Test
    @WithMockUser
    void shouldReturnAppliancesPage() throws Exception {

        when(applianceService.getAllAppliance(0, 10, "id,asc"))
                .thenReturn(page);

        mockMvc.perform(get("/appliances"))
                .andExpect(status().isOk())
                .andExpect(view().name("appliance/appliances"))
                .andExpect(model().attributeExists(
                        "appliancesPage",
                        "appliances",
                        "categories",
                        "manufacturers",
                        "powerTypes"
                ));
    }

    @Test
    @WithMockUser(roles = "AD")
    void shouldOpenAddAppliancePage() throws Exception {

        mockMvc.perform(get("/appliances/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("appliance/newAppliance"))
                .andExpect(model().attributeExists("appliance"));
    }

    @Test
    @WithMockUser(roles = "AD")
    void shouldCreateAppliance() throws Exception {

        mockMvc.perform(post("/appliances/add-appliance")
                        .param("name", "Fridge")
                        .param("model", "FR-1")
                        .param("price", "100.00")
                        .param("manufacturerId", "1")
                        .param("category", "BIG")
                        .param("powerType", "ACCUMULATOR")
                        .param("power", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appliances"));

        verify(applianceService).addAppliance(any(ApplianceDTO.class));
    }

    @Test
    @WithMockUser(roles = "AD")
    void shouldDeleteAppliance() throws Exception {

        when(applianceService.getApplianceById(1L)).thenReturn(appliance);

        mockMvc.perform(get("/appliances/1/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appliances"));

        verify(applianceService).removeAppliance(appliance);
    }

    @Test
    @WithMockUser(roles = "AD")
    void shouldOpenEditPage() throws Exception {

        when(applianceService.getApplianceById(1L)).thenReturn(appliance);

        mockMvc.perform(get("/appliances/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("appliance/updateAppliance"))
                .andExpect(model().attribute("appliance", appliance));
    }

    @Test
    @WithMockUser
    void shouldSearchByModel() throws Exception {

        when(applianceService.searchByModel(eq("FR-1"), anyInt(), anyInt(), anyString()))
                .thenReturn(page);

        mockMvc.perform(get("/appliances/search/model")
                        .param("model", "FR-1"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("modelValue", "FR-1"))
                .andExpect(model().attribute("searchUrl", "/appliances/search/model"));
    }

    @Test
    @WithMockUser
    void shouldSearchByCategory() throws Exception {

        when(applianceService.searchByCategory(eq(Category.BIG), anyInt(), anyInt(), anyString()))
                .thenReturn(page);

        mockMvc.perform(get("/appliances/search/category")
                        .param("category", "BIG"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("searchUrl", "/appliances/search/category"));
    }

    @Test
    @WithMockUser
    void shouldSearchByManufacturer() throws Exception {

        when(manufacturerService.getManufacturer(1L)).thenReturn(manufacturer);
        when(applianceService.searchByManufacturer(eq(manufacturer), anyInt(), anyInt(), anyString()))
                .thenReturn(page);

        mockMvc.perform(get("/appliances/search/manufacturer")
                        .param("manufacturerId", "1"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("manufacturerId", 1L));
    }

    @Test
    @WithMockUser
    void shouldSearchByPowerType() throws Exception {

        when(applianceService.searchByPowerType(eq(PowerType.ACCUMULATOR), anyInt(), anyInt(), anyString()))
                .thenReturn(page);

        mockMvc.perform(get("/appliances/search/power")
                        .param("powerType", "ACCUMULATOR"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("searchUrl", "/appliances/search/power"));
    }

    @Test
    @WithMockUser
    void shouldSearchByName() throws Exception {

        when(applianceService.searchByNamePart(eq("Fridge"), anyInt(), anyInt(), anyString()))
                .thenReturn(page);

        mockMvc.perform(get("/appliances/search/name")
                        .param("namePart", "Fridge"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("namePart", "Fridge"));
    }

    @Test
    @WithMockUser(roles = "AD")
    void shouldUpdateApplianceAndRedirect() throws Exception {

        mockMvc.perform(post("/appliances/update")
                        .param("id", "1")
                        .param("name", "Updated Fridge")
                        .param("model", "FR-200")
                        .param("price", "150.00")
                        .param("manufacturerId", "1")
                        .param("category", "BIG")
                        .param("powerType", "ACCUMULATOR")
                        .param("power", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        verify(applianceService).updateApplianceDetails(any(ApplianceDTO.class));
    }

}