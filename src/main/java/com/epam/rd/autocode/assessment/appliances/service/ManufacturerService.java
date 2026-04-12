package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDTO;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ManufacturerService {

    void createManufacturer (ManufacturerDTO manufacturer);
    void updateManufacturerDetails(ManufacturerDTO manufacturer);
    void removeManufacturer(ManufacturerDTO manufacturer);
    ManufacturerDTO getManufacturer (Long id);
    Page<ManufacturerDTO> getAllManufacturer(int page, int size, String sort);
    List<ManufacturerDTO> getAllManufacturer();
    boolean hasAppliances(ManufacturerDTO manufacturer);

}
