package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDTO;
import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDTO;
import com.epam.rd.autocode.assessment.appliances.mapper.ApplianceMapper;
import com.epam.rd.autocode.assessment.appliances.mapper.ManufacturerMapper;
import com.epam.rd.autocode.assessment.appliances.model.*;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ApplianceServiceImpl implements ApplianceService {

    private final ApplianceRepository applianceRepository;
    private final ManufacturerRepository manufacturerRepository;
    private final ApplianceMapper applianceMapper;
    private final ManufacturerMapper manufacturerMapper;

    public ApplianceServiceImpl(ApplianceRepository applianceRepository, ManufacturerRepository manufacturerRepository, ApplianceMapper applianceMapper, ManufacturerMapper manufacturerMapper) {
        this.applianceRepository = applianceRepository;
        this.manufacturerRepository = manufacturerRepository;
        this.applianceMapper = applianceMapper;
        this.manufacturerMapper = manufacturerMapper;
    }

    @Transactional
    @Override
    public void addAppliance(ApplianceDTO appliance) {
        Manufacturer manufacturer = manufacturerRepository.findById(appliance.getManufacturerId())
                .orElseThrow(() -> new RuntimeException("Manufacturer not found"));
        applianceRepository.save(applianceMapper.toEntity(appliance, manufacturer));
    }

    @Transactional
    @Override
    public void updateApplianceDetails(ApplianceDTO appliance) {
        Appliance existing = applianceRepository.findById(appliance.getId())
                .orElseThrow(() -> new EntityNotFoundException("Appliance not found"));

        Manufacturer manufacturer = manufacturerRepository.findById(appliance.getManufacturerId())
                .orElseThrow(() -> new RuntimeException("Manufacturer not found"));

        existing.setName(appliance.getName());
        existing.setModel(appliance.getModel());
        existing.setDescription(appliance.getDescription());
        existing.setCharacteristic(appliance.getCharacteristic());
        existing.setPower(appliance.getPower());
        existing.setPrice(appliance.getPrice());
        existing.setCategory(applianceMapper.parseCategory(appliance.getCategory()));
        existing.setPowerType(applianceMapper.parsePowerType(appliance.getPowerType()));
        existing.setManufacturer(manufacturer);

        applianceRepository.save(existing);
    }

    @Transactional
    @Override
    public void removeAppliance(ApplianceDTO appliance) {
        if (appliance.getId() == null) {
            throw new EntityNotFoundException("Appliance not found");
        }
        if (!applianceRepository.existsById(appliance.getId())) {
            throw new EntityNotFoundException("Appliance with id " + appliance.getId() + " not found");
        }
        applianceRepository.deleteById(appliance.getId());
    }

    @Override
    public ApplianceDTO getApplianceById(Long id) {
        return applianceMapper.toDto(applianceRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Appliance not found")));
    }

    @Override
    public List<ApplianceDTO> getAllAppliance() {
        return applianceRepository.findAll().stream()
                .map(applianceMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ApplianceDTO> searchByModel(String model) {
        return applianceRepository.findAllByModel(model).stream()
                .map(applianceMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ApplianceDTO> searchByCategory(Category category) {
        return applianceRepository.findAllByCategory(category).stream()
                .map(applianceMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ApplianceDTO> searchByPowerType(PowerType powerType) {
        return applianceRepository.findAllByPowerType(powerType).stream()
                .map(applianceMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ApplianceDTO> searchByManufacturer(ManufacturerDTO manufacturer) {
        return applianceRepository.findAllByManufacturer(manufacturerMapper.toEntity(manufacturer))
                .stream()
                .map(applianceMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ApplianceDTO> searchByNamePart(String partOfName) {
        return applianceRepository.findByNameContainingIgnoreCase(partOfName).stream()
                .map(applianceMapper::toDto)
                .collect(Collectors.toList());
    }

}
