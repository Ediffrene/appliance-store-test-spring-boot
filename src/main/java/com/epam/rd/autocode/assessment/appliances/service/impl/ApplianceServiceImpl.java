package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ApplianceServiceImpl implements ApplianceService {

    private final ApplianceRepository applianceRepository;

    public ApplianceServiceImpl(ApplianceRepository applianceRepository) {
        this.applianceRepository = applianceRepository;
    }

    @Transactional
    @Override
    public void addAppliance(Appliance appliance) {
        applianceRepository.save(appliance);
    }

    @Transactional
    @Override
    public void updateApplianceDetails(Appliance appliance) {
        if (appliance.getId() == null) {
            throw new EntityNotFoundException("Appliance not found");
        }
        if (!applianceRepository.existsById(appliance.getId())) {
            throw new EntityNotFoundException("Appliance with id " + appliance.getId() + " not found");
        }
        applianceRepository.save(appliance);
    }

    @Transactional
    @Override
    public void removeAppliance(Appliance appliance) {
        if (appliance.getId() == null) {
            throw new EntityNotFoundException("Appliance not found");
        }
        if (!applianceRepository.existsById(appliance.getId())) {
            throw new EntityNotFoundException("Appliance with id " + appliance.getId() + " not found");
        }
        applianceRepository.delete(appliance);
    }

    @Override
    public Appliance getApplianceById(Long id) {
        return applianceRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Appliance not found"));
    }

    @Override
    public List<Appliance> getAllAppliance() {
        return applianceRepository.findAll();
    }

    @Override
    public List<Appliance> searchByModel(String model) {
        return applianceRepository.findAllByModel(model);
    }

    @Override
    public List<Appliance> searchByCategory(Category category) {
        return applianceRepository.findAllByCategory(category);
    }

    @Override
    public List<Appliance> searchByPowerType(PowerType powerType) {
        return applianceRepository.findAllByPowerType(powerType);
    }

    @Override
    public List<Appliance> searchByManufacturer(Manufacturer manufacturer) {
        return applianceRepository.findAllByManufacturer(manufacturer);
    }

    @Override
    public List<Appliance> searchByNamePart(String partOfName) {
        return applianceRepository.findByNameContainingIgnoreCase(partOfName);
    }

}
