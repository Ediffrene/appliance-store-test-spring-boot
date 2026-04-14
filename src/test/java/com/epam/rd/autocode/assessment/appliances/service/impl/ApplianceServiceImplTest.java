package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDTO;
import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDTO;
import com.epam.rd.autocode.assessment.appliances.exception.NotFoundException;
import com.epam.rd.autocode.assessment.appliances.mapper.ApplianceMapper;
import com.epam.rd.autocode.assessment.appliances.mapper.ManufacturerMapper;
import com.epam.rd.autocode.assessment.appliances.model.*;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplianceServiceImplTest {

    @Mock
    private ApplianceRepository applianceRepository;

    @Mock
    private ManufacturerRepository manufacturerRepository;

    @Mock
    private ApplianceMapper applianceMapper;

    @Mock
    private ManufacturerMapper manufacturerMapper;

    @InjectMocks
    private ApplianceServiceImpl service;

    @Captor
    private ArgumentCaptor<Pageable> pageableCaptor;

    private Appliance appliance;
    private ApplianceDTO dto;
    private Manufacturer manufacturer;

    @BeforeEach
    void init() {
        manufacturer = new Manufacturer();
        manufacturer.setId(10L);

        appliance = new Appliance();
        appliance.setId(1L);
        appliance.setName("Dishwasher");

        dto = new ApplianceDTO();
        dto.setId(1L);
        dto.setName("Dishwasher");
        dto.setManufacturerId(10L);
        dto.setCategory("BIG");
        dto.setPowerType("ACCUMULATOR");
    }

    @Test
    void addAppliance_shouldSave() {
        when(manufacturerRepository.findById(10L)).thenReturn(Optional.of(manufacturer));
        when(applianceMapper.toEntity(dto, manufacturer)).thenReturn(appliance);

        service.addAppliance(dto);

        verify(applianceRepository).save(appliance);
    }

    @Test
    void addAppliance_shouldThrowIfManufacturerNotFound() {
        when(manufacturerRepository.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.addAppliance(dto))
                .isInstanceOf(NotFoundException.class);

        verify(applianceRepository, never()).save(any());
    }

    @Test
    void updateAppliance_shouldUpdateFields() {
        when(applianceRepository.findById(1L)).thenReturn(Optional.of(appliance));
        when(manufacturerRepository.findById(10L)).thenReturn(Optional.of(manufacturer));
        when(applianceMapper.parseCategory(any())).thenReturn(Category.BIG);
        when(applianceMapper.parsePowerType(any())).thenReturn(PowerType.ACCUMULATOR);

        dto.setName("Updated");

        service.updateApplianceDetails(dto);

        assertThat(appliance.getName()).isEqualTo("Updated");
        assertThat(appliance.getManufacturer()).isEqualTo(manufacturer);

        verify(applianceRepository).save(appliance);
    }

    @Test
    void updateAppliance_shouldThrowIfNotFound() {
        when(applianceRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateApplianceDetails(dto))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void removeAppliance_shouldDelete() {
        when(applianceRepository.existsById(1L)).thenReturn(true);

        service.removeAppliance(dto);

        verify(applianceRepository).deleteById(1L);
    }

    @Test
    void removeAppliance_shouldThrowIfIdNull() {
        dto.setId(null);

        assertThatThrownBy(() -> service.removeAppliance(dto))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getApplianceById_shouldReturnDto() {
        when(applianceRepository.findById(1L)).thenReturn(Optional.of(appliance));
        when(applianceMapper.toDto(appliance)).thenReturn(dto);

        ApplianceDTO result = service.getApplianceById(1L);

        assertThat(result).isEqualTo(dto);
    }

    @Test
    void getApplianceById_shouldThrowIfNotFound() {
        when(applianceRepository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getApplianceById(2L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getAllAppliance_shouldReturnPage() {
        Page<Appliance> page = new PageImpl<>(List.of(appliance));

        when(applianceRepository.findAll(any(Pageable.class))).thenReturn(page);
        when(applianceMapper.toDto(appliance)).thenReturn(dto);

        Page<ApplianceDTO> result = service.getAllAppliance(0, 10, "name,asc");

        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    void searchByModel_shouldCallRepository() {
        when(applianceRepository.findAllByModel(eq("DW"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(appliance)));
        when(applianceMapper.toDto(appliance)).thenReturn(dto);

        service.searchByModel("DW", 0, 5, "name,asc");

        verify(applianceRepository).findAllByModel(eq("DW"), any(Pageable.class));
    }

    @Test
    void searchByCategory_shouldCallRepository() {
        when(applianceRepository.findAllByCategory(eq(Category.BIG), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(appliance)));
        when(applianceMapper.toDto(appliance)).thenReturn(dto);

        service.searchByCategory(Category.BIG, 0, 5, "name,asc");

        verify(applianceRepository).findAllByCategory(eq(Category.BIG), any(Pageable.class));
    }

    @Test
    void searchByManufacturer_shouldUseMapper() {
        ManufacturerDTO mDto = new ManufacturerDTO();
        when(manufacturerMapper.toEntity(mDto)).thenReturn(manufacturer);
        when(applianceRepository.findAllByManufacturer(eq(manufacturer), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(appliance)));
        when(applianceMapper.toDto(appliance)).thenReturn(dto);

        service.searchByManufacturer(mDto, 0, 5, "name,asc");

        verify(manufacturerMapper).toEntity(mDto);
    }

    @Test
    void pageable_shouldBeBuiltCorrectly() {
        when(applianceRepository.findAll(any(Pageable.class))).thenReturn(Page.empty());

        service.getAllAppliance(2, 5, "name,desc");

        verify(applianceRepository).findAll(pageableCaptor.capture());

        Pageable pageable = pageableCaptor.getValue();

        assertThat(pageable.getPageNumber()).isEqualTo(2);
        assertThat(pageable.getPageSize()).isEqualTo(5);
        assertThat(pageable.getSort().getOrderFor("name").getDirection())
                .isEqualTo(Sort.Direction.DESC);
    }

    @Test
    void searchByPowerType_shouldCallRepository() {
        when(applianceRepository.findAllByPowerType(eq(PowerType.ACCUMULATOR), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(appliance)));
        when(applianceMapper.toDto(appliance)).thenReturn(dto);

        Page<ApplianceDTO> result =
                service.searchByPowerType(PowerType.ACCUMULATOR, 0, 5, "name,asc");

        assertThat(result.getContent()).hasSize(1);

        verify(applianceRepository)
                .findAllByPowerType(eq(PowerType.ACCUMULATOR), any(Pageable.class));
    }

    @Test
    void searchByNamePart_shouldCallRepository() {
        when(applianceRepository.findByNameContainingIgnoreCase(eq("wash"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(appliance)));
        when(applianceMapper.toDto(appliance)).thenReturn(dto);

        Page<ApplianceDTO> result =
                service.searchByNamePart("wash", 0, 5, "name,asc");

        assertThat(result.getContent()).hasSize(1);

        verify(applianceRepository)
                .findByNameContainingIgnoreCase(eq("wash"), any(Pageable.class));
    }

    @Test
    void removeAppliance_shouldThrowIfNotExists() {
        when(applianceRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> service.removeAppliance(dto))
                .isInstanceOf(NotFoundException.class);

        verify(applianceRepository).existsById(1L);
        verify(applianceRepository, never()).deleteById(any());
    }
}
