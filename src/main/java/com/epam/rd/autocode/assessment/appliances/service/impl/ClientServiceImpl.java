package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDTO;
import com.epam.rd.autocode.assessment.appliances.mapper.ClientMapper;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;

    public ClientServiceImpl(ClientRepository clientRepository, ClientMapper clientMapper) {
        this.clientRepository = clientRepository;
        this.clientMapper = clientMapper;
    }

    @Transactional
    @Override
    public void registerClient(ClientDTO client, String password, String card) {
        Client clientRep = clientMapper.toEntity(client);
        clientMapper.addSecuredFields(clientRep, password, card);
        clientRepository.save(clientRep);
    }

    @Transactional
    @Override
    public void updateClientProfile(ClientDTO client) {
        Client existing = clientRepository.findById(client.getId())
                .orElseThrow(() -> new EntityNotFoundException("Client not found"));

        existing.setName(client.getName());
        existing.setEmail(client.getEmail());

        clientRepository.save(existing);
    }

    @Transactional
    @Override
    public void removeClient(ClientDTO client) {
        if (client.getId() == null) {
            throw new EntityNotFoundException("Client not found");
        }
        if (!clientRepository.existsById(client.getId())) {
            throw new EntityNotFoundException("Client with id " + client.getId() + " not found");
        }
        clientRepository.deleteById(client.getId());
    }

    @Override
    public ClientDTO getClientById(Long id) {
        return clientMapper.toDto(clientRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Client not found")));
    }

    @Override
    public ClientDTO getClientByEmail(String email) {
        return clientMapper.toDto(clientRepository.findByEmail(email).orElseThrow(() -> new EntityNotFoundException("Client with email " + email + " not found")));
    }

    @Override
    public boolean existClient(Long id) {
        return clientRepository.existsById(id);
    }

    @Override
    public List<ClientDTO> getAllClient() {
        return clientRepository.findAll().stream()
                .map(clientMapper::toDto)
                .collect(Collectors.toList());
    }

}
