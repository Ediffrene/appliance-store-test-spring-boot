package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDTO;
import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDTO;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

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
    public String getAppliance(@RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size,
                               @RequestParam(defaultValue = "id,asc") String sort,
                               Model model) {
        Page<ApplianceDTO> appliancesPage = applianceService.getAllAppliance(page, size, sort);

        fillPageModel(model, appliancesPage, page, size, sort);
        model.addAttribute("searchUrl", "/appliances");
        model.addAttribute("modelValue", model);
        return "appliance/appliances";
    }

    @Secured({"ROLE_AD", "ROLE_EM"})
    @Loggable
    @GetMapping("/add")
    public String addAppliancePage(Model model) {
        model.addAttribute("appliance", new ApplianceDTO());
        model.addAttribute("categories", Category.values());
        model.addAttribute("manufacturers", manufacturerService.getAllManufacturer());
        model.addAttribute("powerTypes", PowerType.values());
        return "appliance/newAppliance";
    }

    @Secured({"ROLE_AD", "ROLE_EM"})
    @Loggable
    @PostMapping("/add-appliance")
    public String addAppliance(@Valid @ModelAttribute("appliance") ApplianceDTO appliance) {
        applianceService.addAppliance(appliance);
        return "redirect:/appliances";
    }

    @Secured({"ROLE_AD", "ROLE_EM"})
    @Loggable
    @GetMapping("/{id}/delete")
    public String deleteAppliance(@PathVariable Long id) {
        ApplianceDTO appliance = applianceService.getApplianceById(id);
        applianceService.removeAppliance(appliance);
        return "redirect:/appliances";
    }

    @Secured({"ROLE_AD", "ROLE_EM"})
    @Loggable
    @GetMapping("/{id}/edit")
    public String editAppliance(@PathVariable Long id, Model model) {

        ApplianceDTO appliance = applianceService.getApplianceById(id);
        model.addAttribute("appliance", appliance);
        model.addAttribute("categories", Category.values());
        model.addAttribute("manufacturers", manufacturerService.getAllManufacturer());
        model.addAttribute("powerTypes", PowerType.values());
        return "appliance/updateAppliance";
    }

    @Secured({"ROLE_AD", "ROLE_EM"})
    @Loggable
    @PostMapping("/update")
    public String updateAppliance(@Valid @ModelAttribute("appliance") ApplianceDTO appliance) {

        applianceService.updateApplianceDetails(appliance);

        return "redirect:/";
    }

    @GetMapping("/search/model")
    public String findByModel(@RequestParam String model,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "10") int size,
                              @RequestParam(defaultValue = "id,asc") String sort,
                              Model modelAttr) {

        Page<ApplianceDTO> appliancesPage =
                applianceService.searchByModel(model, page, size, sort);

        fillPageModel(modelAttr, appliancesPage, page, size, sort);
        modelAttr.addAttribute("searchUrl", "/appliances/search/model");
        modelAttr.addAttribute("modelValue", model);

        return "appliance/appliances";
    }

    @GetMapping("/search/category")
    public String findByCategory(@RequestParam Category category,
                                 @RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "10") int size,
                                 @RequestParam(defaultValue = "id,asc") String sort,
                                 Model model) {

        Page<ApplianceDTO> appliancesPage =
                applianceService.searchByCategory(category, page, size, sort);

        fillPageModel(model, appliancesPage, page, size, sort);
        model.addAttribute("searchUrl", "/appliances/search/category");
        model.addAttribute("category", category);

        return "appliance/appliances";
    }

    @GetMapping("/search/manufacturer")
    public String findByManufacturer(@RequestParam Long manufacturerId,
                                     @RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     @RequestParam(defaultValue = "id,asc") String sort,
                                     Model model) {
        ManufacturerDTO manufacturerDTO = manufacturerService.getManufacturer(manufacturerId);

        Page<ApplianceDTO> appliancesPage =
                applianceService.searchByManufacturer(manufacturerDTO, page, size, sort);

        fillPageModel(model, appliancesPage, page, size, sort);
        model.addAttribute("searchUrl", "/appliances/search/manufacturer");
        model.addAttribute("manufacturerId", manufacturerId);

        return "appliance/appliances";
    }

    @GetMapping("/search/power")
    public String findByPower(@RequestParam PowerType powerType,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "10") int size,
                              @RequestParam(defaultValue = "id,asc") String sort,
                              Model model) {

        Page<ApplianceDTO> appliancesPage =
                applianceService.searchByPowerType(powerType, page, size, sort);

        fillPageModel(model, appliancesPage, page, size, sort);
        model.addAttribute("searchUrl", "/appliances/search/power");
        model.addAttribute("powerType", powerType);

        return "appliance/appliances";
    }

    @GetMapping("/search/name")
    public String findByName(@RequestParam String namePart,
                             @RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "10") int size,
                             @RequestParam(defaultValue = "id,asc") String sort,
                             Model model) {

        Page<ApplianceDTO> appliancesPage = applianceService.searchByNamePart(namePart, page, size, sort);

        fillPageModel(model, appliancesPage, page, size, sort);
        model.addAttribute("searchUrl", "/appliances/search/name");
        model.addAttribute("namePart", namePart);

        return "appliance/appliances";
    }

    private void fillPageModel(Model model,
                               Page<ApplianceDTO> pageData,
                               int page,
                               int size,
                               String sort) {

        model.addAttribute("appliancesPage", pageData);
        model.addAttribute("appliances", pageData.getContent());

        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", pageData.getTotalPages());
        model.addAttribute("size", size);
        model.addAttribute("sort", sort);

        model.addAttribute("categories", Category.values());
        model.addAttribute("manufacturers", manufacturerService.getAllManufacturer());
        model.addAttribute("powerTypes", PowerType.values());
    }

}

