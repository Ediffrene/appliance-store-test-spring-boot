package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.config.PasswordValidator;
import com.epam.rd.autocode.assessment.appliances.dto.ClientDTO;
import com.epam.rd.autocode.assessment.appliances.exception.NotFoundException;
import com.epam.rd.autocode.assessment.appliances.exception.ValidationException;
import com.epam.rd.autocode.assessment.appliances.mapper.ClientMapper;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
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

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceImplTest {

    @Mock
    private ClientRepository repository;

    @Mock
    private ClientMapper mapper;

    @Mock
    private PasswordValidator passwordValidator;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private ClientServiceImpl service;

    @Captor
    private ArgumentCaptor<Client> clientCaptor;

    @Captor
    private ArgumentCaptor<Pageable> pageableCaptor;

    private ClientDTO dto;
    private Client entity;

    @BeforeEach
    void init() {
        dto = new ClientDTO();
        dto.setId(1L);
        dto.setName("John");
        dto.setEmail("john@mail.com");

        entity = new Client();
        entity.setId(1L);
        entity.setName("John");
        entity.setEmail("john@mail.com");
    }

    @Test
    void registerClient_shouldSaveClientWithEncodedPassword() {
        when(mapper.toEntity(dto)).thenReturn(entity);
        when(passwordValidator.isValid("pass123")).thenReturn(true);
        when(passwordEncoder.encode("pass123")).thenReturn("hashed");

        service.registerClient(dto, "pass123", "card123");

        verify(repository).save(clientCaptor.capture());

        Client saved = clientCaptor.getValue();
        assertThat(saved.getPassword()).isEqualTo("hashed");
        assertThat(saved.getCard()).isEqualTo("card123");
    }

    @Test
    void registerClient_shouldThrowIfPasswordInvalid() {
        when(mapper.toEntity(dto)).thenReturn(entity);
        when(passwordValidator.isValid("bad")).thenReturn(false);

        assertThatThrownBy(() -> service.registerClient(dto, "bad", "card"))
                .isInstanceOf(ValidationException.class);

        verify(repository, never()).save(any());
    }

    @Test
    void updateClientProfile_shouldUpdateNameAndEmail() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));

        dto.setName("New Name");
        dto.setEmail("new@mail.com");

        service.updateClientProfile(dto);

        verify(repository).save(clientCaptor.capture());

        Client saved = clientCaptor.getValue();
        assertThat(saved.getName()).isEqualTo("New Name");
        assertThat(saved.getEmail()).isEqualTo("new@mail.com");
    }

    @Test
    void updateClientProfile_shouldThrowIfNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateClientProfile(dto))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void removeClient_shouldDelete() {
        when(repository.existsById(1L)).thenReturn(true);

        service.removeClient(dto);

        verify(repository).deleteById(1L);
    }

    @Test
    void removeClient_shouldThrowIfIdNull() {
        dto.setId(null);

        assertThatThrownBy(() -> service.removeClient(dto))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void removeClient_shouldThrowIfNotExists() {
        when(repository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> service.removeClient(dto))
                .isInstanceOf(NotFoundException.class);

        verify(repository, never()).deleteById(any());
    }

    @Test
    void getClientById_shouldReturnDto() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        ClientDTO result = service.getClientById(1L);

        assertThat(result).isEqualTo(dto);
    }

    @Test
    void getClientById_shouldThrowIfNotFound() {
        when(repository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getClientById(2L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getAllClient_shouldReturnPage() {
        Page<Client> page = new PageImpl<>(List.of(entity));

        when(repository.findAll(any(Pageable.class))).thenReturn(page);
        when(mapper.toDto(entity)).thenReturn(dto);

        Page<ClientDTO> result = service.getAllClient(0, 10, "name,asc");

        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    void getAllClient_shouldUsePagingAndSort() {
        when(repository.findAll(any(Pageable.class))).thenReturn(Page.empty());

        service.getAllClient(2, 5, "name,desc");

        verify(repository).findAll(pageableCaptor.capture());

        Pageable pageable = pageableCaptor.getValue();

        assertThat(pageable.getPageNumber()).isEqualTo(2);
        assertThat(pageable.getPageSize()).isEqualTo(5);
        assertThat(pageable.getSort().getOrderFor("name").getDirection())
                .isEqualTo(Sort.Direction.DESC);
    }

    @Test
    void getAllClient_shouldUseAscByDefault() {
        when(repository.findAll(any(Pageable.class))).thenReturn(Page.empty());

        service.getAllClient(0, 10, "name");

        verify(repository).findAll(pageableCaptor.capture());

        Pageable pageable = pageableCaptor.getValue();

        assertThat(pageable.getSort().getOrderFor("name").getDirection())
                .isEqualTo(Sort.Direction.ASC);
    }
}
