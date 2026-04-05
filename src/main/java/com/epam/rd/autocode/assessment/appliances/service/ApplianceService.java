package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;

import java.util.List;

public interface ApplianceService {

    void addAppliance(Appliance appliance);
    void updateApplianceDetails(Appliance appliance);
    void removeAppliance(Appliance appliance);
    Appliance getApplianceById (Long id);
    List<Appliance> getAllAppliance ();
    List<Appliance> searchByModel(String model);
    List<Appliance> searchByCategory(Category category);
    List<Appliance> searchByPowerType(PowerType powerType);
    List<Appliance> searchByManufacturer(Manufacturer manufacturer);
    List<Appliance> searchByNamePart(String partOfName);

}
