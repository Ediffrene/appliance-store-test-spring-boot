package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDTO;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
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
@RequestMapping("/appliances")
@Validated
public class ApplianceController {
    private final ApplianceService applianceService;
    private final ManufacturerService manufacturerService;

    public ApplianceController(ApplianceService applianceService, ManufacturerService manufacturerService) {
        this.applianceService = applianceService;
        this.manufacturerService = manufacturerService;
    }

    @Loggable
    @GetMapping
    public String getAppliance(Model model) {
        model.addAttribute("appliances", applianceService.getAllAppliance());
        return "appliance/appliances";
    }

    @Loggable
    @GetMapping("/add")
    public String addAppliancePage(Model model) {
        model.addAttribute("appliance", new ApplianceDTO());
        model.addAttribute("categories", Category.values());
        model.addAttribute("manufacturers", manufacturerService.getAllManufacturer());
        model.addAttribute("powerTypes", PowerType.values());
        return "appliance/newAppliance";
    }

    @Loggable
    @PostMapping("/add-appliance")
    public String addAppliance(ApplianceDTO appliance) {
        applianceService.addAppliance(appliance);
        return "redirect:/appliances";
    }

    @Loggable
    @GetMapping("/{id}/delete")
    public String deleteAppliance(@PathVariable Long id) {
        ApplianceDTO appliance = applianceService.getApplianceById(id);
        applianceService.removeAppliance(appliance);
        return "redirect:/appliances";
    }
}

