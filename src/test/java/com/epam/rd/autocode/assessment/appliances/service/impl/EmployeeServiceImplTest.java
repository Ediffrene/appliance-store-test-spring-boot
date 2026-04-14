package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.config.PasswordValidator;
import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDTO;
import com.epam.rd.autocode.assessment.appliances.exception.NotFoundException;
import com.epam.rd.autocode.assessment.appliances.exception.ValidationException;
import com.epam.rd.autocode.assessment.appliances.mapper.EmployeeMapper;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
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
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository repository;

    @Mock
    private EmployeeMapper mapper;

    @Mock
    private PasswordValidator passwordValidator;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private EmployeeServiceImpl service;

    @Captor
    private ArgumentCaptor<Employee> employeeCaptor;

    @Captor
    private ArgumentCaptor<Pageable> pageableCaptor;

    private EmployeeDTO dto;
    private Employee entity;

    @BeforeEach
    void init() {
        dto = new EmployeeDTO();
        dto.setId(1L);
        dto.setName("John");
        dto.setEmail("john@mail.com");
        dto.setDepartment("IT");

        entity = new Employee();
        entity.setId(1L);
        entity.setName("John");
        entity.setEmail("john@mail.com");
        entity.setDepartment("IT");
    }

    @Test
    void hireEmployee_shouldSaveWithEncodedPassword() {
        when(mapper.toEntity(dto)).thenReturn(entity);
        when(passwordValidator.isValid("pass123")).thenReturn(true);
        when(passwordEncoder.encode("pass123")).thenReturn("hashed");

        service.hireEmployee(dto, "pass123");

        verify(repository).save(employeeCaptor.capture());

        Employee saved = employeeCaptor.getValue();
        assertThat(saved.getPassword()).isEqualTo("hashed");
    }

    @Test
    void hireEmployee_shouldThrowIfPasswordInvalid() {
        when(mapper.toEntity(dto)).thenReturn(entity);
        when(passwordValidator.isValid("bad")).thenReturn(false);

        assertThatThrownBy(() -> service.hireEmployee(dto, "bad"))
                .isInstanceOf(ValidationException.class);

        verify(repository, never()).save(any());
    }

    @Test
    void updateEmployee_shouldUpdateFields() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));

        dto.setName("New");
        dto.setEmail("new@mail.com");
        dto.setDepartment("HR");

        service.updateEmployeeDetails(dto);

        verify(repository).save(employeeCaptor.capture());

        Employee saved = employeeCaptor.getValue();
        assertThat(saved.getName()).isEqualTo("New");
        assertThat(saved.getEmail()).isEqualTo("new@mail.com");
        assertThat(saved.getDepartment()).isEqualTo("HR");
    }

    @Test
    void updateEmployee_shouldThrowIfNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateEmployeeDetails(dto))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void fireEmployee_shouldDelete() {
        when(repository.existsById(1L)).thenReturn(true);

        service.fireEmployee(dto);

        verify(repository).deleteById(1L);
    }

    @Test
    void fireEmployee_shouldThrowIfIdNull() {
        dto.setId(null);

        assertThatThrownBy(() -> service.fireEmployee(dto))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void fireEmployee_shouldThrowIfNotExists() {
        when(repository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> service.fireEmployee(dto))
                .isInstanceOf(NotFoundException.class);

        verify(repository, never()).deleteById(any());
    }

    @Test
    void getEmployee_shouldReturnDto() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        EmployeeDTO result = service.getEmployee(1L);

        assertThat(result).isEqualTo(dto);
    }

    @Test
    void getEmployee_shouldThrowIfNotFound() {
        when(repository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getEmployee(2L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getAllEmployee_page_shouldReturnData() {
        Page<Employee> page = new PageImpl<>(List.of(entity));

        when(repository.findAll(any(Pageable.class))).thenReturn(page);
        when(mapper.toDto(entity)).thenReturn(dto);

        Page<EmployeeDTO> result = service.getAllEmployee(0, 10, "name,asc");

        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    void getAllEmployee_page_shouldUsePaging() {
        when(repository.findAll(any(Pageable.class))).thenReturn(Page.empty());

        service.getAllEmployee(2, 5, "name,desc");

        verify(repository).findAll(pageableCaptor.capture());

        Pageable pageable = pageableCaptor.getValue();

        assertThat(pageable.getPageNumber()).isEqualTo(2);
        assertThat(pageable.getPageSize()).isEqualTo(5);
        assertThat(pageable.getSort().getOrderFor("name").getDirection())
                .isEqualTo(Sort.Direction.DESC);
    }

    @Test
    void getAllEmployee_list_shouldReturnAll() {
        Employee e2 = new Employee();
        e2.setId(2L);
        e2.setName("Jane");

        EmployeeDTO dto2 = new EmployeeDTO();
        dto2.setId(2L);
        dto2.setName("Jane");

        when(repository.findAll()).thenReturn(List.of(entity, e2));
        when(mapper.toDto(entity)).thenReturn(dto);
        when(mapper.toDto(e2)).thenReturn(dto2);

        List<EmployeeDTO> result = service.getAllEmployee();

        assertThat(result).hasSize(2);
    }

    @Test
    void getAllEmployee_list_shouldReturnEmpty() {
        when(repository.findAll()).thenReturn(Collections.emptyList());

        List<EmployeeDTO> result = service.getAllEmployee();

        assertThat(result).isEmpty();
    }
}
