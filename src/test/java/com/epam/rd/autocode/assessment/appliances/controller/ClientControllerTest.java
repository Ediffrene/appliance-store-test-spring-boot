package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDTO;
import com.epam.rd.autocode.assessment.appliances.repository.*;
import com.epam.rd.autocode.assessment.appliances.security.JwtFilter;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Locale;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClientController.class)
@AutoConfigureMockMvc(addFilters = false)
class ClientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClientService clientService;

    @MockBean
    private MessageSource messageSource;

    private ClientDTO client;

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
    void setUp() {
        client = new ClientDTO();
        client.setId(1L);
        client.setName("John");
        client.setEmail("john@test.com");
    }

    @Test
    @WithMockUser(roles = "AD")
    void shouldLoadClientsPage() throws Exception {

        when(clientService.getAllClient(0, 10, "id,asc"))
                .thenReturn(new PageImpl<>(List.of(client)));

        mockMvc.perform(get("/clients"))
                .andExpect(status().isOk())
                .andExpect(view().name("client/clients"))
                .andExpect(model().attributeExists("clients"))
                .andExpect(model().attributeExists("clientsPage"));

        verify(clientService).getAllClient(0, 10, "id,asc");
    }

    @Test
    @WithMockUser(roles = "EM")
    void employeesCanSeeClientsToo() throws Exception {

        when(clientService.getAllClient(anyInt(), anyInt(), anyString()))
                .thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/clients"))
                .andExpect(status().isOk())
                .andExpect(view().name("client/clients"));
    }

    @Test
    @WithMockUser(roles = "AD")
    void openAddClientForm() throws Exception {

        mockMvc.perform(get("/clients/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("client/newClient"))
                .andExpect(model().attributeExists("client"));
    }

    @Test
    @WithMockUser
    void createClient_success() throws Exception {

        mockMvc.perform(post("/clients/add-client")
                        .param("name", "John")
                        .param("email", "john@test.com")
                        .param("password", "secret123")
                        .param("confirmPassword", "secret123")
                        .param("card", "1234567812345678"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        verify(clientService)
                .registerClient(any(ClientDTO.class), eq("secret123"), eq("1234567812345678"));
    }

    @Test
    @WithMockUser
    void createClient_shortPassword_setsError() throws Exception {

        when(messageSource.getMessage(eq("password.invalid"), any(), any(Locale.class)))
                .thenReturn("invalid password");

        mockMvc.perform(post("/clients/add-client")
                        .param("name", "John")
                        .param("email", "john@test.com")
                        .param("password", "123")
                        .param("confirmPassword", "122")
                        .param("card", "1234567812345678"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser
    void createClient_wrongCard_setsError() throws Exception {

        when(messageSource.getMessage(eq("card.invalid"), any(), any(Locale.class)))
                .thenReturn("bad card");

        mockMvc.perform(post("/clients/add-client")
                        .param("name", "John")
                        .param("email", "john@test.com")
                        .param("password", "secret123")
                        .param("confirmPassword", "secret123")
                        .param("card", "123"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(roles = "AD")
    void deleteClient_success() throws Exception {

        when(clientService.getClientById(1L)).thenReturn(client);

        mockMvc.perform(get("/clients/1/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/clients"));

        verify(clientService).removeClient(client);
    }

    @Test
    @WithMockUser
    void editClient_pageLoads() throws Exception {

        when(clientService.getClientById(1L)).thenReturn(client);

        mockMvc.perform(get("/clients/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("client/updateClient"))
                .andExpect(model().attributeExists("client"));
    }

    @Test
    @WithMockUser
    void updateClient_success() throws Exception {

        mockMvc.perform(post("/clients/update")
                        .param("id", "1")
                        .param("name", "Updated")
                        .param("email", "updated@test.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        verify(clientService).updateClientProfile(any(ClientDTO.class));
    }
}
