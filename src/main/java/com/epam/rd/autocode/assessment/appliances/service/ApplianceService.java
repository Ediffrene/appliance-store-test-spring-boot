package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDTO;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDTO;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;

import java.util.List;

public interface ApplianceService {

    void addAppliance(ApplianceDTO appliance);
    void updateApplianceDetails(ApplianceDTO appliance);
    void removeAppliance(ApplianceDTO appliance);
    ApplianceDTO getApplianceById (Long id);
    List<ApplianceDTO> getAllAppliance ();
    List<ApplianceDTO> searchByModel(String model);
    List<ApplianceDTO> searchByCategory(Category category);
    List<ApplianceDTO> searchByPowerType(PowerType powerType);
    List<ApplianceDTO> searchByManufacturer(ManufacturerDTO manufacturer);
    List<ApplianceDTO> searchByNamePart(String partOfName);

}
