package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;

import java.util.List;

public interface ManufacturerService {

    void createManufacturer (Manufacturer manufacturer);
    void updateManufacturerDetails(Manufacturer manufacturer);
    void removeManufacturer(Manufacturer manufacturer);
    Manufacturer getManufacturer (Long id);
    List<Manufacturer> getAllManufacturer();
    boolean hasAppliances(Manufacturer manufacturer);

}
