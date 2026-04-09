package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.dto.ClientDTO;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Secured({"ROLE_AD", "ROLE_EM"})
@Controller
@RequestMapping("/clients")
@Validated
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @Loggable
    @GetMapping
    public String getClients(Model model) {
        model.addAttribute("clients", clientService.getAllClient());
        return "client/clients";
    }

    @Loggable
    @GetMapping("/add")
    public String addClientPage(Model model) {
        model.addAttribute("client", new ClientDTO());
        return "client/newClient";
    }

    @Loggable
    @PostMapping("/add-client")
    public String addClient(ClientDTO client, String password, String card) {
        clientService.registerClient(client, password, card);
        return "redirect:/clients";
    }

    @Loggable
    @GetMapping("/{id}/delete")
    public String deleteClient(@PathVariable Long id) {
        ClientDTO client = clientService.getClientById(id);
        clientService.removeClient(client);
        return "redirect:/clients";
    }
    
}
