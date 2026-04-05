package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/appliances")
public class ApplianceController {
    private final ApplianceService applianceService;
    private final ManufacturerService manufacturerService;

    public ApplianceController(ApplianceService applianceService, ManufacturerService manufacturerService) {
        this.applianceService = applianceService;
        this.manufacturerService = manufacturerService;
    }

    @GetMapping
    public String getAppliance(Model model) {
        model.addAttribute("appliances", applianceService.getAllAppliance());
        return "appliance/appliances";
    }

    @GetMapping("/add")
    public String addAppliancePage(Model model) {
        model.addAttribute("appliance", new Appliance());
        model.addAttribute("categories", Category.values());
        model.addAttribute("manufacturers", manufacturerService.getAllManufacturer());
        model.addAttribute("powerTypes", PowerType.values());
        return "appliance/newAppliance";
    }

    @PostMapping("/add-appliance")
    public String addAppliance(Appliance appliance) {
        applianceService.addAppliance(appliance);
        return "redirect:/appliances";
    }

    @GetMapping("/{id}/delete")
    public String deleteAppliance(@PathVariable Long id) {
        Appliance appliance = applianceService.getApplianceById(id);
        applianceService.removeAppliance(appliance);
        return "redirect:/appliances";
    }
}

