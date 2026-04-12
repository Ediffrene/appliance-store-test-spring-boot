package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.config.CustomUserDetails;
import com.epam.rd.autocode.assessment.appliances.config.CustomUserDetailsService;
import com.epam.rd.autocode.assessment.appliances.dto.ClientDTO;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;

@Controller
@RequestMapping("/clients")
@Validated
public class ClientController {

    private final ClientService clientService;
    private final MessageSource messageSource;
    private final CustomUserDetailsService customUserDetailsService;

    public ClientController(ClientService clientService, MessageSource messageSource, CustomUserDetailsService customUserDetailsService) {
        this.clientService = clientService;
        this.messageSource = messageSource;
        this.customUserDetailsService = customUserDetailsService;
    }

    @Secured({"ROLE_AD", "ROLE_EM"})
    @Loggable
    @GetMapping
    public String getClients(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,asc") String sort,
            Model model
    ) {

        Page<ClientDTO> clientsPage = clientService.getAllClient(page, size, sort);

        model.addAttribute("clientsPage", clientsPage);
        model.addAttribute("clients", clientsPage.getContent());

        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", clientsPage.getTotalPages());
        model.addAttribute("size", size);
        model.addAttribute("sort", sort);;

        return "client/clients";
    }

    @Secured({"ROLE_AD", "ROLE_EM"})
    @Loggable
    @GetMapping("/add")
    public String addClientPage(Model model) {
        model.addAttribute("client", new ClientDTO());
        return "client/newClient";
    }

    @Loggable
    @PostMapping("/add-client")
    public String addClient(
            @Valid @ModelAttribute("client") ClientDTO client,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            @RequestParam String card,
            Model model,
            Locale locale
    ) {

        if (password == null || password.length() < 6) {
            model.addAttribute("passwordError",
                    messageSource.getMessage("password.invalid", null, locale));
        }

        if (!password.equals(confirmPassword)) {
            model.addAttribute("confirmPasswordError",
                    messageSource.getMessage("password.mismatch", null, locale));
        }

        if (card == null || !card.matches("\\d{16}")) {
            model.addAttribute("cardError",
                    messageSource.getMessage("card.invalid", null, locale));
        }

        clientService.registerClient(client, password, card);

        return "redirect:/";
    }

    @Loggable
    @PostMapping("/reg-client")
    public String registerClient(
            @Valid @ModelAttribute("client") ClientDTO client,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            @RequestParam String card,
            Model model,
            Locale locale
    ) {
        if (password == null || password.length() < 6) {
            model.addAttribute("passwordError",
                    messageSource.getMessage("password.invalid", null, locale));
        }

        if (!password.equals(confirmPassword)) {
            model.addAttribute("confirmPasswordError",
                    messageSource.getMessage("password.mismatch", null, locale));
        }

        if (card == null || !card.matches("\\d{16}")) {
            model.addAttribute("cardError",
                    messageSource.getMessage("card.invalid", null, locale));
        }

        clientService.registerClient(client, password, card);

        CustomUserDetails userDetails = (CustomUserDetails) customUserDetailsService.loadUserByUsername(client.getEmail());

        Authentication auth = new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
        );

        SecurityContextHolder.getContext().setAuthentication(auth);

        return "redirect:/";
    }

    @Secured({"ROLE_AD", "ROLE_EM"})
    @Loggable
    @GetMapping("/{id}/delete")
    public String deleteClient(@PathVariable Long id) {
        clientService.removeClient(clientService.getClientById(id));
        return "redirect:/clients";
    }

    @Loggable
    @GetMapping("/{id}/edit")
    public String editClient(@PathVariable Long id, Model model) {

        ClientDTO client = clientService.getClientById(id);
        model.addAttribute("client", client);

        return "client/updateClient";
    }

    @Loggable
    @PostMapping("/update")
    public String updateClient(@Valid @ModelAttribute("client") ClientDTO client) {

        clientService.updateClientProfile(client);

        return "redirect:/";
    }
    
}
