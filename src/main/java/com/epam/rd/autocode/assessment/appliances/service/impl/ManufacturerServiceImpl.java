package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ManufacturerServiceImpl implements ManufacturerService {

    private final ManufacturerRepository manufacturerRepository;
    private final ApplianceService applianceService;

    public ManufacturerServiceImpl(ManufacturerRepository manufacturerRepository, ApplianceService applianceService) {
        this.manufacturerRepository = manufacturerRepository;
        this.applianceService = applianceService;
    }

    @Transactional
    @Override
    public void createManufacturer(Manufacturer manufacturer) {
        manufacturerRepository.save(manufacturer);
    }

    @Transactional
    @Override
    public void updateManufacturerDetails(Manufacturer manufacturer) {
        if (manufacturer.getId() == null) {
            throw new EntityNotFoundException("Manufacturer not found");
        }
        if (!manufacturerRepository.existsById(manufacturer.getId())) {
            throw new EntityNotFoundException("Manufacturer with id " + manufacturer.getId() + " not found");
        }
        manufacturerRepository.save(manufacturer);
    }

    @Transactional
    @Override
    public void removeManufacturer(Manufacturer manufacturer) {
        if (manufacturer.getId() == null) {
            throw new EntityNotFoundException("Manufacturer not found");
        }
        if (!manufacturerRepository.existsById(manufacturer.getId())) {
            throw new EntityNotFoundException("Manufacturer " + manufacturer.getName() + " not found");
        }
        manufacturerRepository.delete(manufacturer);
    }

    @Override
    public Manufacturer getManufacturer(Long id) {
        return manufacturerRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Manufacturer not found"));
    }

    @Override
    public List<Manufacturer> getAllManufacturer() {
        return manufacturerRepository.findAll();
    }

    @Override
    public boolean hasAppliances(Manufacturer manufacturer) {
        return !applianceService.searchByManufacturer(manufacturer).isEmpty();
    }

}
