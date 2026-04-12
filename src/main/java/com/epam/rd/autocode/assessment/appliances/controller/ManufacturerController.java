package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDTO;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Secured({"ROLE_AD", "ROLE_EM"})
@Controller
@RequestMapping("/manufacturers")
@Validated
public class ManufacturerController {
    private final ManufacturerService manufacturerService;

    public ManufacturerController(ManufacturerService manufacturerService) {
        this.manufacturerService = manufacturerService;
    }

    @Loggable
    @GetMapping
    public String getManufacturers(@RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   @RequestParam(defaultValue = "id,asc") String sort,
                                   Model model) {
        Page<ManufacturerDTO> manufacturersPage = manufacturerService.getAllManufacturer(page, size, sort);

        model.addAttribute("manufacturersPage", manufacturersPage);
        model.addAttribute("manufacturers", manufacturersPage.getContent());

        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", manufacturersPage.getTotalPages());
        model.addAttribute("size", size);
        model.addAttribute("sort", sort);;
        return "manufacture/manufacturers";
    }

    @Loggable
    @GetMapping("/add")
    public String addManufacturerPage(Model model) {
        model.addAttribute("manufacturer", new ManufacturerDTO());
        return "manufacture/newManufacturer";
    }

    @Loggable
    @PostMapping("/add-manufacturer")
    public String addManufacturer(@Valid @ModelAttribute("manufacturer") ManufacturerDTO manufacturer) {
        manufacturerService.createManufacturer(manufacturer);
        return "redirect:/manufacturers";
    }

    @Loggable
    @GetMapping("/{id}/delete")
    public String deleteManufacturer(@PathVariable Long id) {
        ManufacturerDTO manufacturer = manufacturerService.getManufacturer(id);
        manufacturerService.removeManufacturer(manufacturer);
        return "redirect:/manufacturers";
    }

    @Loggable
    @GetMapping("/{id}/edit")
    public String editManufacturer(@PathVariable Long id, Model model) {

        ManufacturerDTO manufacturer = manufacturerService.getManufacturer(id);
        model.addAttribute("manufacturer", manufacturer);

        return "manufacture/updateManufacturer";
    }

    @Loggable
    @PostMapping("/update")
    public String updateManufacturer(@Valid @ModelAttribute("manufacturer") ManufacturerDTO manufacturer) {

        manufacturerService.updateManufacturerDetails(manufacturer);

        return "redirect:/";
    }

}
