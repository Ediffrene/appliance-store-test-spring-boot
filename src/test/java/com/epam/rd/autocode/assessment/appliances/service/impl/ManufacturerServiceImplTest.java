package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDTO;
import com.epam.rd.autocode.assessment.appliances.exception.NotFoundException;
import com.epam.rd.autocode.assessment.appliances.mapper.ManufacturerMapper;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ManufacturerServiceImplTest {
    @Mock
    private ManufacturerRepository repository;

    @Mock
    private ManufacturerMapper mapper;

    @InjectMocks
    private ManufacturerServiceImpl service;

    @Captor
    private ArgumentCaptor<Manufacturer> manufacturerCaptor;

    @Captor
    private ArgumentCaptor<Pageable> pageableCaptor;

    private ManufacturerDTO dto;
    private Manufacturer entity;

    @BeforeEach
    void init() {
        dto = new ManufacturerDTO();
        dto.setId(1L);
        dto.setName("Samsung");

        entity = new Manufacturer();
        entity.setId(1L);
        entity.setName("Samsung");
    }

    @Test
    void createManufacturer_shouldSaveMappedEntity() {
        when(mapper.toEntity(dto)).thenReturn(entity);

        service.createManufacturer(dto);

        verify(mapper).toEntity(dto);
        verify(repository).save(entity);
    }

    @Test
    void updateManufacturer_shouldUpdateName() {
        dto.setName("LG");

        when(repository.findById(1L)).thenReturn(Optional.of(entity));

        service.updateManufacturerDetails(dto);

        verify(repository).save(manufacturerCaptor.capture());
        Manufacturer saved = manufacturerCaptor.getValue();

        assertThat(saved.getName()).isEqualTo("LG");
        assertThat(saved.getId()).isEqualTo(1L);
    }

    @Test
    void updateManufacturer_shouldThrowIfNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateManufacturerDetails(dto))
                .isInstanceOf(NotFoundException.class);

        verify(repository, never()).save(any());
    }

    @Test
    void removeManufacturer_shouldDeleteById() {
        when(repository.existsById(1L)).thenReturn(true);

        service.removeManufacturer(dto);

        verify(repository).deleteById(1L);
    }

    @Test
    void removeManufacturer_shouldThrowIfIdNull() {
        dto.setId(null);

        assertThatThrownBy(() -> service.removeManufacturer(dto))
                .isInstanceOf(NotFoundException.class);

        verify(repository, never()).deleteById(any());
    }

    @Test
    void removeManufacturer_shouldThrowIfNotExists() {
        when(repository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> service.removeManufacturer(dto))
                .isInstanceOf(NotFoundException.class);

        verify(repository, never()).deleteById(any());
    }

    @Test
    void getManufacturer_shouldReturnDto() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        ManufacturerDTO result = service.getManufacturer(1L);

        assertThat(result).isEqualTo(dto);
        verify(mapper).toDto(entity);
    }

    @Test
    void getManufacturer_shouldThrowIfNotFound() {
        when(repository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getManufacturer(2L))
                .isInstanceOf(NotFoundException.class);

        verify(mapper, never()).toDto(any());
    }

    @Test
    void getAllManufacturer_page_shouldReturnPage() {
        Page<Manufacturer> page = new PageImpl<>(List.of(entity));

        when(repository.findAll(any(Pageable.class))).thenReturn(page);
        when(mapper.toDto(entity)).thenReturn(dto);

        Page<ManufacturerDTO> result =
                service.getAllManufacturer(0, 10, "name,asc");

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0)).isEqualTo(dto);
    }

    @Test
    void getAllManufacturer_page_shouldUseCorrectPaging() {
        when(repository.findAll(any(Pageable.class)))
                .thenReturn(Page.empty());

        service.getAllManufacturer(2, 5, "name,desc");

        verify(repository).findAll(pageableCaptor.capture());

        Pageable pageable = pageableCaptor.getValue();

        assertThat(pageable.getPageNumber()).isEqualTo(2);
        assertThat(pageable.getPageSize()).isEqualTo(5);

        Sort.Order order = pageable.getSort().getOrderFor("name");
        assertThat(order).isNotNull();
        assertThat(order.getDirection()).isEqualTo(Sort.Direction.DESC);
    }

    @Test
    void getAllManufacturer_list_shouldReturnAll() {
        Manufacturer second = new Manufacturer();
        second.setId(2L);
        second.setName("LG");

        ManufacturerDTO dto2 = new ManufacturerDTO();
        dto2.setId(2L);
        dto2.setName("LG");

        when(repository.findAll()).thenReturn(List.of(entity, second));
        when(mapper.toDto(entity)).thenReturn(dto);
        when(mapper.toDto(second)).thenReturn(dto2);

        List<ManufacturerDTO> result = service.getAllManufacturer();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("Samsung");
        assertThat(result.get(1).getName()).isEqualTo("LG");
    }

    @Test
    void getAllManufacturer_list_shouldReturnEmpty() {
        when(repository.findAll()).thenReturn(Collections.emptyList());

        List<ManufacturerDTO> result = service.getAllManufacturer();

        assertThat(result).isEmpty();
        verify(mapper, never()).toDto(any());
    }
}