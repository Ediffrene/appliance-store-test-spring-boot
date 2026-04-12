package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDTO;
import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDTO;
import com.epam.rd.autocode.assessment.appliances.exception.NotFoundException;
import com.epam.rd.autocode.assessment.appliances.mapper.ApplianceMapper;
import com.epam.rd.autocode.assessment.appliances.mapper.ManufacturerMapper;
import com.epam.rd.autocode.assessment.appliances.model.*;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

    @Loggable
    @Transactional
    @Override
    public void addAppliance(ApplianceDTO appliance) {
        Manufacturer manufacturer = manufacturerRepository.findById(appliance.getManufacturerId())
                .orElseThrow(() -> new NotFoundException("manufacturer.notfound"));
        applianceRepository.save(applianceMapper.toEntity(appliance, manufacturer));
    }

    @Loggable
    @Transactional
    @Override
    public void updateApplianceDetails(ApplianceDTO appliance) {
        Appliance existing = applianceRepository.findById(appliance.getId())
                .orElseThrow(() -> new NotFoundException("appliance.notfound"));

        Manufacturer manufacturer = manufacturerRepository.findById(appliance.getManufacturerId())
                .orElseThrow(() -> new NotFoundException("manufacturer.notfound"));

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

    @Loggable
    @Transactional
    @Override
    public void removeAppliance(ApplianceDTO appliance) {
        if (appliance.getId() == null) {
            throw new NotFoundException("appliance.notfound");
        }
        if (!applianceRepository.existsById(appliance.getId())) {
            throw new NotFoundException("appliance.notfound.by.id", appliance.getId());
        }
        applianceRepository.deleteById(appliance.getId());
    }

    @Loggable
    @Override
    public ApplianceDTO getApplianceById(Long id) {
        return applianceMapper.toDto(applianceRepository.findById(id).orElseThrow(() -> new NotFoundException("appliance.notfound")));
    }

    @Loggable
    @Override
    public Page<ApplianceDTO> getAllAppliance(int page, int size, String sort) {
        return applianceRepository.findAll(buildPageable(page, size, sort))
                .map(applianceMapper::toDto);
    }

    @Loggable
    @Override
    public Page<ApplianceDTO> searchByModel(String model, int page, int size, String sort) {
        return applianceRepository.findAllByModel(model, buildPageable(page, size, sort))
                .map(applianceMapper::toDto);
    }

    @Loggable
    @Override
    public Page<ApplianceDTO> searchByCategory(Category category, int page, int size, String sort) {
        return applianceRepository.findAllByCategory(category, buildPageable(page, size, sort))
                .map(applianceMapper::toDto);
    }

    @Loggable
    @Override
    public Page<ApplianceDTO> searchByPowerType(PowerType powerType, int page, int size, String sort) {
        return applianceRepository.findAllByPowerType(powerType, buildPageable(page, size, sort))
                .map(applianceMapper::toDto);
    }

    @Loggable
    @Override
    public Page<ApplianceDTO> searchByManufacturer(ManufacturerDTO manufacturer, int page, int size, String sort) {
        return applianceRepository.findAllByManufacturer(manufacturerMapper.toEntity(manufacturer), buildPageable(page, size, sort))
                .map(applianceMapper::toDto);
    }

    @Loggable
    @Override
    public List<ApplianceDTO> searchByManufacturer(ManufacturerDTO manufacturer) {
        return applianceRepository.findAllByManufacturer(manufacturerMapper.toEntity(manufacturer)).stream()
                .map(applianceMapper::toDto)
                .collect(Collectors.toList());
    }

    @Loggable
    @Override
    public Page<ApplianceDTO> searchByNamePart(String partOfName, int page, int size, String sort) {
        return applianceRepository.findByNameContainingIgnoreCase(partOfName, buildPageable(page, size, sort))
                .map(applianceMapper::toDto);
    }

    private Pageable buildPageable(int page, int size, String sort) {
        String[] parts = sort.split(",");
        String field = parts[0];
        String direction = parts.length > 1 ? parts[1] : "asc";

        Sort.Direction dir = direction.equalsIgnoreCase("asc")
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        return PageRequest.of(page, size, Sort.by(dir, field));
    }

}
