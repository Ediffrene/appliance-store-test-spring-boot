package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDTO;
import com.epam.rd.autocode.assessment.appliances.exception.NotFoundException;
import com.epam.rd.autocode.assessment.appliances.mapper.ManufacturerMapper;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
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

    @Loggable
    @Transactional
    @Override
    public void createManufacturer(ManufacturerDTO manufacturer) {
        manufacturerRepository.save(manufacturerMapper.toEntity(manufacturer));
    }

    @Loggable
    @Transactional
    @Override
    public void updateManufacturerDetails(ManufacturerDTO manufacturer) {
        Manufacturer existing = manufacturerRepository.findById(manufacturer.getId())
                .orElseThrow(() -> new NotFoundException("manufacturer.notfound"));

        existing.setName(manufacturer.getName());
        manufacturerRepository.save(existing);
    }

    @Loggable
    @Transactional
    @Override
    public void removeManufacturer(ManufacturerDTO manufacturer) {
        if (manufacturer.getId() == null) {
            throw new NotFoundException("manufacturer.notfound");
        }
        if (!manufacturerRepository.existsById(manufacturer.getId())) {
            throw new NotFoundException("manufacturer.notfound.by.name", manufacturer.getName());
        }
        manufacturerRepository.deleteById(manufacturer.getId());
    }

    @Loggable
    @Override
    public ManufacturerDTO getManufacturer(Long id) {
        return manufacturerMapper.toDto(manufacturerRepository.findById(id).orElseThrow(() -> new NotFoundException("manufacturer.notfound")));
    }

    @Loggable
    @Override
    public List<ManufacturerDTO> getAllManufacturer() {
        return manufacturerRepository.findAll().stream()
                .map(manufacturerMapper::toDto)
                .collect(Collectors.toList());
    }

    @Loggable
    @Override
    public boolean hasAppliances(ManufacturerDTO manufacturer) {
        return !applianceService.searchByManufacturer(manufacturer).isEmpty();
    }

}
