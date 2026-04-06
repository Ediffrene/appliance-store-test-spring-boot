package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDTO;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/manufacturers")
public class ManufacturerController {
    private final ManufacturerService manufacturerService;

    public ManufacturerController(ManufacturerService manufacturerService) {
        this.manufacturerService = manufacturerService;
    }

    @GetMapping
    public String getManufacturers(Model model) {
        model.addAttribute("manufacturers", manufacturerService.getAllManufacturer());
        return "manufacture/manufacturers";
    }

    @GetMapping("/add")
    public String addManufacturerPage(Model model) {
        model.addAttribute("manufacturer", new ManufacturerDTO());
        return "manufacture/newManufacturer";
    }

    @PostMapping("/add-manufacturer")
    public String addManufacturer(ManufacturerDTO manufacturer) {
        manufacturerService.createManufacturer(manufacturer);
        return "redirect:/manufacturers";
    }

    @GetMapping("/{id}/delete")
    public String deleteManufacturer(@PathVariable Long id) {
        ManufacturerDTO manufacturer = manufacturerService.getManufacturer(id);
        manufacturerService.removeManufacturer(manufacturer);
        return "redirect:/manufacturers";
    }
}
