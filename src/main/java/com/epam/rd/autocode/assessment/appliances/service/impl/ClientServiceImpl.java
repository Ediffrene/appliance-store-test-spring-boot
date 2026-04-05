package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;

    public ClientServiceImpl(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Transactional
    @Override
    public void registerClient(Client client) {
        clientRepository.save(client);
    }

    @Transactional
    @Override
    public void updateClientProfile(Client client) {
        if (client.getId() == null) {
            throw new EntityNotFoundException("Client not found");
        }
        if (!clientRepository.existsById(client.getId())) {
            throw new EntityNotFoundException("Client with id " + client.getId() + " not found");
        }
        clientRepository.save(client);
    }

    @Transactional
    @Override
    public void removeClient(Client client) {
        if (client.getId() == null) {
            throw new EntityNotFoundException("Client not found");
        }
        if (!clientRepository.existsById(client.getId())) {
            throw new EntityNotFoundException("Client with id " + client.getId() + " not found");
        }
        clientRepository.delete(client);
    }

    @Override
    public Client getClientById(Long id) {
        return clientRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Client not found"));
    }

    @Override
    public Client getClientByEmail(String email) {
        return clientRepository.findByEmail(email).orElseThrow(() -> new EntityNotFoundException("Client with email " + email + " not found"));
    }

    @Override
    public boolean existClient(Long id) {
        return clientRepository.existsById(id);
    }

    @Override
    public List<Client> getAllClient() {
        return clientRepository.findAll();
    }
}
