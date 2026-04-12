package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDTO;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDTO;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ApplianceService {

    void addAppliance(ApplianceDTO appliance);
    void updateApplianceDetails(ApplianceDTO appliance);
    void removeAppliance(ApplianceDTO appliance);
    ApplianceDTO getApplianceById (Long id);
    Page<ApplianceDTO> getAllAppliance (int page, int size, String sort);
    Page<ApplianceDTO> searchByModel(String model, int page, int size, String sort);
    Page<ApplianceDTO> searchByCategory(Category category, int page, int size, String sort);
    Page<ApplianceDTO> searchByPowerType(PowerType powerType, int page, int size, String sort);
    Page<ApplianceDTO> searchByManufacturer(ManufacturerDTO manufacturer, int page, int size, String sort);
    Page<ApplianceDTO> searchByNamePart(String partOfName, int page, int size, String sort);
    List<ApplianceDTO> searchByManufacturer(ManufacturerDTO manufacturer);

}
