package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDTO;
import com.epam.rd.autocode.assessment.appliances.mapper.ManufacturerMapper;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ManufacturerServiceImpl implements ManufacturerService {

    private final ManufacturerRepository manufacturerRepository;
    private final ApplianceService applianceService;
    private final ManufacturerMapper manufacturerMapper;

    public ManufacturerServiceImpl(ManufacturerRepository manufacturerRepository, ApplianceService applianceService, ManufacturerMapper manufacturerMapper) {
        this.manufacturerRepository = manufacturerRepository;
        this.applianceService = applianceService;
        this.manufacturerMapper = manufacturerMapper;
    }

    @Transactional
    @Override
    public void createManufacturer(ManufacturerDTO manufacturer) {
        manufacturerRepository.save(manufacturerMapper.toEntity(manufacturer));
    }

    @Transactional
    @Override
    public void updateManufacturerDetails(ManufacturerDTO manufacturer) {
        Manufacturer existing = manufacturerRepository.findById(manufacturer.getId())
                .orElseThrow(() -> new EntityNotFoundException("Manufacturer not found"));

        existing.setName(manufacturer.getName());
        manufacturerRepository.save(existing);
    }

    @Transactional
    @Override
    public void removeManufacturer(ManufacturerDTO manufacturer) {
        if (manufacturer.getId() == null) {
            throw new EntityNotFoundException("Manufacturer not found");
        }
        if (!manufacturerRepository.existsById(manufacturer.getId())) {
            throw new EntityNotFoundException("Manufacturer " + manufacturer.getName() + " not found");
        }
        manufacturerRepository.deleteById(manufacturer.getId());
    }

    @Override
    public ManufacturerDTO getManufacturer(Long id) {
        return manufacturerMapper.toDto(manufacturerRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Manufacturer not found")));
    }

    @Override
    public List<ManufacturerDTO> getAllManufacturer() {
        return manufacturerRepository.findAll().stream()
                .map(manufacturerMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public boolean hasAppliances(ManufacturerDTO manufacturer) {
        return !applianceService.searchByManufacturer(manufacturer).isEmpty();
    }

}
