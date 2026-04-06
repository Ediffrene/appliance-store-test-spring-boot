package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDTO;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping
    public String getClients(Model model) {
        model.addAttribute("clients", clientService.getAllClient());
        return "client/clients";
    }

    @GetMapping("/add")
    public String addClientPage(Model model) {
        model.addAttribute("client", new ClientDTO());
        return "client/newClient";
    }

    @PostMapping("/add-client")
    public String addClient(ClientDTO client, String password, String card) {
        clientService.registerClient(client, password, card);
        return "redirect:/clients";
    }

    @GetMapping("/{id}/delete")
    public String deleteClient(@PathVariable Long id) {
        ClientDTO client = clientService.getClientById(id);
        clientService.removeClient(client);
        return "redirect:/clients";
    }
    
}
