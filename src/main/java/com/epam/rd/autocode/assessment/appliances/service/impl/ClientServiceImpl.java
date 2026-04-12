package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.config.PasswordValidator;
import com.epam.rd.autocode.assessment.appliances.dto.ClientDTO;
import com.epam.rd.autocode.assessment.appliances.exception.NotFoundException;
import com.epam.rd.autocode.assessment.appliances.exception.ValidationException;
import com.epam.rd.autocode.assessment.appliances.mapper.ClientMapper;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;
    private final PasswordValidator passwordValidator;
    private final PasswordEncoder passwordEncoder;

    public ClientServiceImpl(ClientRepository clientRepository, ClientMapper clientMapper, PasswordValidator passwordValidator, PasswordEncoder passwordEncoder) {
        this.clientRepository = clientRepository;
        this.clientMapper = clientMapper;
        this.passwordValidator = passwordValidator;
        this.passwordEncoder = passwordEncoder;
    }

    @Loggable
    @Transactional
    @Override
    public void registerClient(ClientDTO client, String password, String card) {
        Client clientRep = clientMapper.toEntity(client);
        addSecuredFields(clientRep, password, card);
        clientRepository.save(clientRep);
    }

    @Loggable
    @Transactional
    @Override
    public void updateClientProfile(ClientDTO client) {
        Client existing = clientRepository.findById(client.getId())
                .orElseThrow(() -> new NotFoundException("client.notfound"));

        existing.setName(client.getName());
        existing.setEmail(client.getEmail());

        clientRepository.save(existing);
    }

    @Loggable
    @Transactional
    @Override
    public void removeClient(ClientDTO client) {
        if (client.getId() == null) {
            throw new NotFoundException("client.notfound");
        }
        if (!clientRepository.existsById(client.getId())) {
            throw new NotFoundException("client.notfound.by.id", client.getId());
        }
        clientRepository.deleteById(client.getId());
    }

    @Loggable
    @Override
    public ClientDTO getClientById(Long id) {
        return clientMapper.toDto(clientRepository.findById(id).orElseThrow(() -> new NotFoundException("client.notfound")));
    }

    @Loggable
    @Override
    public ClientDTO getClientByEmail(String email) {
        return clientMapper.toDto(clientRepository.findByEmail(email).orElseThrow(() -> new NotFoundException("client.notfound.by.email", email)));
    }

    @Loggable
    @Override
    public boolean existClient(Long id) {
        return clientRepository.existsById(id);
    }

    @Loggable
    @Override
    public Page<ClientDTO> getAllClient(int page, int size, String sort) {
        return clientRepository.findAll(buildPageable(page, size, sort))
                .map(clientMapper::toDto);
    }

    private void addSecuredFields(Client client, String password, String card){
        if (!passwordValidator.isValid(password)) {
            throw new ValidationException("password.invalid");
        }
        String hashed = passwordEncoder.encode(password);
        client.setPassword(hashed);
        client.setCard(card);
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
